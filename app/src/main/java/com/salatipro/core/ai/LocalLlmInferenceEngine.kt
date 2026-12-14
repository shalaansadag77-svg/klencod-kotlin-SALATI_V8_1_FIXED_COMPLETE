package com.salatipro.core.ai

import android.app.ActivityManager
import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File

enum class LlmLoadStatus(val arabicLabel: String) {
    UNLOADED("غير محمّل"),
    LOADING("جاري تحميل النموذج العصبي..."),
    READY("جاهز للاستدلال العصبي محلياً"),
    ERROR("فشل التحميل")
}

data class LlmRuntimeMetrics(
    val status: LlmLoadStatus = LlmLoadStatus.UNLOADED,
    val loadedModelName: String? = null,
    val activeBackend: String = "—",
    val loadTimeMs: Long = 0L,
    val lastResponseTimeMs: Long = 0L,
    val appRamUsedMb: Long = 0L,
    val availableSystemRamMb: Long = 0L,
    val errorMessage: String? = null
)

/**
 * Genuine On-Device Neural LLM Inference Engine backed by Google AI Edge MediaPipe (tasks-genai).
 * Loads quantized LiteRT `.task` bundles (e.g. Gemma 3 1B/2B INT4, Gemma 2B INT4, Qwen 3 LiteRT),
 * attempts GPU acceleration with automatic CPU (XNNPACK) fallback, maintains multi-turn
 * LlmInferenceSession context, streams real generated tokens via generateResponseAsync, and supports cancellation.
 */
class LocalLlmInferenceEngine(private val context: Context) {

    private var llmInference: LlmInference? = null
    private var session: LlmInferenceSession? = null

    private val _metrics = MutableStateFlow(LlmRuntimeMetrics())
    val metrics: StateFlow<LlmRuntimeMetrics> = _metrics.asStateFlow()

    val isReady: Boolean
        get() = llmInference != null && session != null && _metrics.value.status == LlmLoadStatus.READY

    suspend fun loadModel(modelFile: File, preferGpu: Boolean = true): Result<Unit> = withContext(Dispatchers.IO) {
        val validationErr = validateTaskModelFile(modelFile)
        if (validationErr != null) {
            _metrics.value = snapshotMetrics(LlmLoadStatus.ERROR, modelName = modelFile.name, error = validationErr)
            return@withContext Result.failure(IllegalArgumentException(validationErr))
        }

        close()
        _metrics.value = snapshotMetrics(LlmLoadStatus.LOADING, modelName = modelFile.name)
        val startMs = System.currentTimeMillis()

        val backendsToTry = if (preferGpu) {
            listOf(LlmInference.Backend.GPU, LlmInference.Backend.CPU)
        } else {
            listOf(LlmInference.Backend.CPU)
        }

        var lastError: Throwable? = null
        for (backend in backendsToTry) {
            val attempt = runCatching {
                val options = LlmInference.LlmInferenceOptions.builder()
                    .setModelPath(modelFile.absolutePath)
                    .setMaxTokens(1024)
                    .setPreferredBackend(backend)
                    .build()
                val inference = LlmInference.createFromOptions(context.applicationContext, options)
                val sessionOptions = LlmInferenceSession.LlmInferenceSessionOptions.builder()
                    .setTemperature(0.7f)
                    .setTopK(40)
                    .setTopP(0.95f)
                    .build()
                val createdSession = LlmInferenceSession.createFromOptions(inference, sessionOptions)
                llmInference = inference
                session = createdSession
                backend
            }
            if (attempt.isSuccess) {
                val chosen = attempt.getOrThrow()
                val elapsed = System.currentTimeMillis() - startMs
                _metrics.value = snapshotMetrics(
                    status = LlmLoadStatus.READY,
                    modelName = modelFile.name,
                    backend = if (chosen == LlmInference.Backend.GPU) "GPU (OpenCL)" else "CPU (XNNPACK)",
                    loadMs = elapsed
                )
                return@withContext Result.success(Unit)
            } else {
                lastError = attempt.exceptionOrNull()
            }
        }

        val errMsg = "تعذر تحميل النموذج عبر MediaPipe LiteRT: ${lastError?.localizedMessage ?: "تأكد أن الملف بصيغة .task متوافقة"}"
        _metrics.value = snapshotMetrics(LlmLoadStatus.ERROR, modelName = modelFile.name, error = errMsg)
        Result.failure(lastError ?: IllegalStateException(errMsg))
    }

    suspend fun generateStreaming(
        prompt: String,
        onPartialToken: (String) -> Unit,
        onCompleted: (String, Long) -> Unit,
        onError: (String) -> Unit
    ) = withContext(Dispatchers.IO) {
        val activeSession = session
        if (activeSession == null) {
            onError("النموذج العصبي غير محمّل حالياً. افتح مدير النماذج لتحميل ملف .task أولاً.")
            return@withContext
        }
        val startMs = System.currentTimeMillis()
        val fullBuffer = StringBuilder()
        runCatching {
            activeSession.addQueryChunk(prompt)
            activeSession.generateResponseAsync { partialResult, done ->
                if (!partialResult.isNullOrEmpty()) {
                    fullBuffer.append(partialResult)
                    onPartialToken(fullBuffer.toString())
                }
                if (done) {
                    val elapsed = System.currentTimeMillis() - startMs
                    _metrics.value = _metrics.value.copy(
                        lastResponseTimeMs = elapsed,
                        appRamUsedMb = currentAppRamMb(),
                        availableSystemRamMb = availableSystemRamMb()
                    )
                    onCompleted(fullBuffer.toString().trim(), elapsed)
                }
            }
        }.onFailure { err ->
            onError("خطأ أثناء الاستدلال العصبي: ${err.localizedMessage ?: "تعذر إكمال التوليد"}")
        }
    }

    fun cancelGeneration() {
        runCatching { session?.cancelGenerateResponseAsync() }
    }

    suspend fun resetConversationSession() = withContext(Dispatchers.IO) {
        val inference = llmInference ?: return@withContext
        runCatching {
            session?.close()
            val sessionOptions = LlmInferenceSession.LlmInferenceSessionOptions.builder()
                .setTemperature(0.7f)
                .setTopK(40)
                .setTopP(0.95f)
                .build()
            session = LlmInferenceSession.createFromOptions(inference, sessionOptions)
        }
    }

    fun close() {
        runCatching { session?.close() }
        session = null
        runCatching { llmInference?.close() }
        llmInference = null
        _metrics.value = snapshotMetrics(LlmLoadStatus.UNLOADED)
    }

    private fun snapshotMetrics(
        status: LlmLoadStatus,
        modelName: String? = null,
        backend: String = "—",
        loadMs: Long = 0L,
        error: String? = null
    ): LlmRuntimeMetrics {
        return LlmRuntimeMetrics(
            status = status,
            loadedModelName = modelName,
            activeBackend = backend,
            loadTimeMs = loadMs,
            appRamUsedMb = currentAppRamMb(),
            availableSystemRamMb = availableSystemRamMb(),
            errorMessage = error
        )
    }

    private fun currentAppRamMb(): Long {
        val rt = Runtime.getRuntime()
        return (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L)
    }

    private fun availableSystemRamMb(): Long {
        return runCatching {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val mi = ActivityManager.MemoryInfo()
            am.getMemoryInfo(mi)
            mi.availMem / (1024L * 1024L)
        }.getOrDefault(0L)
    }

    private fun validateTaskModelFile(file: File): String? {
        if (!file.exists() || !file.canRead()) {
            return "ملف النموذج غير موجود في المسار: ${file.name}"
        }
        if (!file.name.endsWith(".task", ignoreCase = true)) {
            return "صيغة الملف غير مدعومة (${file.name}). يتطلب محرك MediaPipe LiteRT ملفاً بصيغة .task."
        }
        if (file.length() < 1024L * 1024L) {
            return "حجم ملف النموذج صغير جداً أو غير مكتمل (${file.length() / 1024} KB). يرجى تثبيت ملف .task كامل."
        }
        val header = ByteArray(4)
        val read = runCatching { file.inputStream().use { it.read(header) } }.getOrDefault(0)
        val isZip = read == 4 &&
            header[0] == 0x50.toByte() && header[1] == 0x4B.toByte() &&
            header[2] == 0x03.toByte() && header[3] == 0x04.toByte()
        if (!isZip) {
            return "ترويسة الملف غير متوافقة مع حزمة MediaPipe LiteRT (.task)."
        }
        return null
    }

}
