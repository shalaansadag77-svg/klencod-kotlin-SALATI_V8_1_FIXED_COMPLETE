package com.salatipro

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModelProvider
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.MainViewModelFactory
import com.salatipro.presentation.navigation.SalatiProApp
import com.salatipro.presentation.theme.SalatiProTheme

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: MainViewModel
    private val pendingAdhkarCategory = mutableStateOf<String?>(null)

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshReadiness()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as SalatiProApplication
        viewModel = ViewModelProvider(this, MainViewModelFactory(app.container, applicationContext))[MainViewModel::class.java]
        pendingAdhkarCategory.value = intent?.getStringExtra(EXTRA_OPEN_ADHKAR_CATEGORY)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            val settings by viewModel.settings.collectAsState()
            SalatiProTheme(
                themeMode = settings.themeMode,
                accent = settings.colorAccent,
                language = settings.language
            ) {
                SalatiProApp(
                    viewModel = viewModel,
                    initialAdhkarCategory = pendingAdhkarCategory.value,
                    onConsumeAdhkarCategory = { pendingAdhkarCategory.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val cat = intent.getStringExtra(EXTRA_OPEN_ADHKAR_CATEGORY)
        if (!cat.isNullOrBlank()) {
            pendingAdhkarCategory.value = cat
        }
    }

    override fun onResume() {
        super.onResume()
        if (::viewModel.isInitialized) {
            viewModel.refreshReadiness()
        }
    }

    companion object {
        const val EXTRA_OPEN_ADHKAR_CATEGORY = "extra_open_adhkar_category"
    }
}