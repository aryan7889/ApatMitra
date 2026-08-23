package com.example.aapatmitra

import android.app.Application
import android.util.Log
import com.example.aapatmitra.data.cloud.AapatMitraBackgroundDispatcherService
import com.example.aapatmitra.data.cloud.CloudDispatcherService
import com.example.aapatmitra.data.cloud.EmergencyAlertNotifier

/**
 * Application entry point for AapatMitra Emergency Network.
 * Ensures the background dispatch listener and notification channels
 * are initialized immediately on app process creation.
 */
class AapatMitraApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        Log.d("AapatMitraApp", "AapatMitra Application onCreate - initializing 24x7 background engine")

        // 1. Initialize notification channels
        EmergencyAlertNotifier.createNotificationChannel(this)

        // 2. Set application context for cloud dispatcher
        CloudDispatcherService.setApplicationContext(this)

        // 3. Start background foreground service for 24x7 SOS listening & notifications
        AapatMitraBackgroundDispatcherService.startService(this)
    }
}
