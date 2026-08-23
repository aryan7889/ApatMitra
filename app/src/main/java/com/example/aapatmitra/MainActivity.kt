package com.example.aapatmitra

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.example.aapatmitra.data.cloud.CloudDispatcherService
import com.example.aapatmitra.data.cloud.EmergencyAlertNotifier
import com.example.aapatmitra.model.AppRole
import com.example.aapatmitra.ui.MainAppScreen
import com.example.aapatmitra.ui.theme.AapatMitraTheme
import com.example.aapatmitra.viewmodel.AapatMitraViewModel

/**
 * Main Launcher Activity for AapatMitra Citizen & Emergency App.
 * Launches directly into the Citizen Emergency SOS & Medical Services.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: AapatMitraViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        viewModel.refreshLocation()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        CloudDispatcherService.setApplicationContext(applicationContext)
        EmergencyAlertNotifier.createNotificationChannel(applicationContext)

        val permissionsToRequest = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val missingPermissions = permissionsToRequest.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isNotEmpty()) {
            requestPermissionLauncher.launch(missingPermissions.toTypedArray())
        }

        viewModel.setAppRole(AppRole.PATIENT)
        com.example.aapatmitra.data.cloud.AapatMitraBackgroundDispatcherService.startService(applicationContext)
        CloudDispatcherService.startSyncLoop(applicationContext, isDriverApp = false)

        if (intent?.getBooleanExtra(EmergencyAlertNotifier.EXTRA_OPEN_ANGEL_PORTAL, false) == true) {
            viewModel.isAngelModalOpen.value = true
        }

        setContent {
            AapatMitraTheme {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EmergencyAlertNotifier.EXTRA_OPEN_ANGEL_PORTAL, false)) {
            viewModel.isAngelModalOpen.value = true
        }
    }
}

