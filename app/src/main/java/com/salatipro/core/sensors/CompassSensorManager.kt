package com.salatipro.core.sensors

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.os.Build
import android.view.Surface
import android.view.WindowManager
import com.salatipro.core.calculation.QiblaCalculator
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.abs
import kotlin.math.sqrt

data class CompassReading(
    val magneticAzimuthDegrees: Float = 0f,
    val trueAzimuthDegrees: Float = 0f,
    val pitchDegrees: Float = 0f,
    val rollDegrees: Float = 0f,
    val isPhoneFlat: Boolean = true,
    val declinationDegrees: Float = 0f,
    val magneticFieldMicroTesla: Float = 45f,
    val hasMagneticInterference: Boolean = false,
    val accuracy: Int = SensorManager.SENSOR_STATUS_UNRELIABLE,
    val sensorAvailable: Boolean = true,
    val sensorSource: String = ""
)

/**
 * High-accuracy Android compass sensor manager:
 * - Uses TYPE_ROTATION_VECTOR (preferred) with Accelerometer + Magnetometer fallback
 * - Remaps coordinate system for current display rotation (0/90/180/270)
 * - Prevents gimbal-lock heading flips when phone is tilted upright
 * - Applies GeomagneticField magnetic declination to separate magnetic vs true geographic heading
 * - Snaps immediately on first sample, then applies low-lag circular low-pass filtering
 */
class CompassSensorManager(private val context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private fun currentDisplayRotation(): Int {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
                dm?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
            } else {
                val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
                @Suppress("DEPRECATION")
                wm.defaultDisplay.rotation
            }
        }.getOrDefault(Surface.ROTATION_0)
    }

    private fun remapForScreenAndTilt(inMatrix: FloatArray, outMatrix: FloatArray) {
        val tempOrientation = FloatArray(3)
        SensorManager.getOrientation(inMatrix, tempOrientation)
        val pitchDeg = Math.toDegrees(tempOrientation[1].toDouble()).toFloat()
        val rot = currentDisplayRotation()

        // When phone is held upright (>65 deg tilt), remap Z axis to prevent gimbal-lock heading flips
        val (axisX, axisY) = if (abs(pitchDeg) > 65f) {
            when (rot) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Z to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Z to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Z
            }
        } else {
            when (rot) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
        }
        SensorManager.remapCoordinateSystem(inMatrix, axisX, axisY, outMatrix)
    }

    fun observeAzimuth(latitude: Double = QiblaCalculator.KAABA_LAT, longitude: Double = QiblaCalculator.KAABA_LON): Flow<CompassReading> = callbackFlow {
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotationSensor == null && (accelSensor == null || magSensor == null)) {
            trySend(CompassReading(sensorAvailable = false, accuracy = SensorManager.SENSOR_STATUS_NO_CONTACT))
            awaitClose { }
            return@callbackFlow
        }

        val declination = runCatching {
            GeomagneticField(latitude.toFloat(), longitude.toFloat(), 0f, System.currentTimeMillis()).declination
        }.getOrDefault(0f)

        val rawMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasGeo = false
        var initialized = false
        var smoothedMagAzimuth = 0f
        var smoothedPitch = 0f
        var smoothedRoll = 0f
        var currentAccuracy = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
        var fieldStrengthUt = 45f

        val sourceLabel = if (rotationSensor != null) "Rotation Vector + Magnetometer" else "Accelerometer + Magnetometer"

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                var rawMagneticAzimuth: Float? = null
                var rawPitch = smoothedPitch
                var rawRoll = smoothedRoll

                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rawMatrix, event.values)
                        remapForScreenAndTilt(rawMatrix, remappedMatrix)
                        SensorManager.getOrientation(remappedMatrix, orientation)
                        rawMagneticAzimuth = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        rawPitch = Math.toDegrees(orientation[1].toDouble()).toFloat()
                        rawRoll = Math.toDegrees(orientation[2].toDouble()).toFloat()
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        if (!hasGravity) {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                            hasGravity = true
                        } else {
                            for (i in 0..2) gravity[i] = 0.8f * gravity[i] + 0.2f * event.values[i]
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        if (!hasGeo) {
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                            hasGeo = true
                        } else {
                            for (i in 0..2) geomagnetic[i] = 0.8f * geomagnetic[i] + 0.2f * event.values[i]
                        }
                        fieldStrengthUt = sqrt(
                            event.values[0] * event.values[0] +
                                event.values[1] * event.values[1] +
                                event.values[2] * event.values[2]
                        )
                    }
                }

                if (rawMagneticAzimuth == null && hasGravity && hasGeo) {
                    if (SensorManager.getRotationMatrix(rawMatrix, null, gravity, geomagnetic)) {
                        remapForScreenAndTilt(rawMatrix, remappedMatrix)
                        SensorManager.getOrientation(remappedMatrix, orientation)
                        rawMagneticAzimuth = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        rawPitch = Math.toDegrees(orientation[1].toDouble()).toFloat()
                        rawRoll = Math.toDegrees(orientation[2].toDouble()).toFloat()
                    }
                }

                rawMagneticAzimuth?.let { target ->
                    if (!initialized) {
                        smoothedMagAzimuth = target
                        smoothedPitch = rawPitch
                        smoothedRoll = rawRoll
                        initialized = true
                    } else {
                        val diff = ((target - smoothedMagAzimuth + 540f) % 360f) - 180f
                        // Adaptive alpha: responsive on large turns, smooth on micro-jitter
                        val alpha = if (abs(diff) > 25f) 0.32f else 0.18f
                        smoothedMagAzimuth = (smoothedMagAzimuth + alpha * diff + 360f) % 360f
                        smoothedPitch += 0.20f * (rawPitch - smoothedPitch)
                        smoothedRoll += 0.20f * (rawRoll - smoothedRoll)
                    }

                    val trueAzimuth = QiblaCalculator.magneticToTrueHeading(
                        smoothedMagAzimuth.toDouble(),
                        declination.toDouble()
                    ).toFloat()

                    val interference = fieldStrengthUt < 22f || fieldStrengthUt > 68f ||
                        currentAccuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW
                    val isFlat = abs(smoothedPitch) <= 22f && abs(smoothedRoll) <= 22f

                    trySend(
                        CompassReading(
                            magneticAzimuthDegrees = smoothedMagAzimuth,
                            trueAzimuthDegrees = trueAzimuth,
                            pitchDegrees = smoothedPitch,
                            rollDegrees = smoothedRoll,
                            isPhoneFlat = isFlat,
                            declinationDegrees = declination,
                            magneticFieldMicroTesla = fieldStrengthUt,
                            hasMagneticInterference = interference,
                            accuracy = currentAccuracy,
                            sensorAvailable = true,
                            sensorSource = sourceLabel
                        )
                    )
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    currentAccuracy = accuracy
                }
            }
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_GAME)
            if (magSensor != null) {
                sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
            }
        } else {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_GAME)
            sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_GAME)
        }

        awaitClose { sensorManager.unregisterListener(listener) }
    }
}
