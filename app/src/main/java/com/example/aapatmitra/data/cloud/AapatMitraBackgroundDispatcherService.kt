package com.example.aapatmitra.data.cloud

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.aapatmitra.DriverActivity
import com.example.aapatmitra.MainActivity
import com.example.aapatmitra.R
import com.example.aapatmitra.model.AppRole
import com.example.aapatmitra.model.EmergencyDispatcherHub
import kotlinx.coroutines.*

/**
 * 24x7 Persistent Foreground Service for AapatMitra.
 * Keeps the real-time cloud dispatch snapshot listener and emergency channel active
 * even when the app is closed, minimized, or the device is locked.
 * Automatically sounds emergency sirens and delivers heads-up dispatch notifications.
 */
class AapatMitraBackgroundDispatcherService : Service() {

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Default + serviceJob)
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "AapatMitra Background Dispatcher Service created")
        EmergencyAlertNotifier.createNotificationChannel(this)
        CloudDispatcherService.setApplicationContext(applicationContext)

        acquireWakeLock()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "AapatMitra Background Dispatcher Service onStartCommand")

        val notification = buildForegroundNotification()

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val serviceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                } else {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                }
                startForeground(EmergencyAlertNotifier.BG_SERVICE_NOTIFICATION_ID, notification, serviceType)
            } else {
                startForeground(EmergencyAlertNotifier.BG_SERVICE_NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            Log.e(TAG, "startForeground error: ${e.message}")
            startForeground(EmergencyAlertNotifier.BG_SERVICE_NOTIFICATION_ID, notification)
        }

        // Ensure cloud snapshot sync loop is running in background
        val isDriver = (EmergencyDispatcherHub.appRole.value == AppRole.DRIVER)
        CloudDispatcherService.startSyncLoop(applicationContext, isDriverApp = isDriver)

        return START_STICKY
    }

    private fun buildForegroundNotification(): Notification {
        val isDriver = (EmergencyDispatcherHub.appRole.value == AppRole.DRIVER)
        val targetActivity = if (isDriver) DriverActivity::class.java else MainActivity::class.java

        val launchIntent = Intent(this, targetActivity).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isDriver) "🚑 AapatMitra Driver Emergency Dispatch Active" else "🛡️ AapatMitra 24x7 Emergency Guard Active"
        val desc = if (isDriver) "Monitoring live SOS dispatches in background • Ready for alerts" else "Connected to Emergency Dispatch Network • Ready for alerts"

        return NotificationCompat.Builder(this, EmergencyAlertNotifier.BG_SERVICE_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(desc)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .setColor(0xFFDC2626.toInt())
            .build()
    }

    private fun acquireWakeLock() {
        try {
            val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
            wakeLock = powerManager?.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "AapatMitra:BackgroundDispatchWakeLock"
            )?.apply {
                setReferenceCounted(false)
                acquire(10 * 60 * 1000L /* 10 minutes timeout, renewed on sync */)
            }
        } catch (e: Exception) {
            Log.w(TAG, "WakeLock could not be acquired: ${e.message}")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "AapatMitra Background Dispatcher Service destroyed")
        try {
            wakeLock?.let {
                if (it.isHeld) it.release()
            }
        } catch (_: Exception) {}
        serviceJob.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val TAG = "BgDispatcherService"

        fun startService(context: Context) {
            try {
                val intent = Intent(context, AapatMitraBackgroundDispatcherService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    ContextCompat.startForegroundService(context, intent)
                } else {
                    context.startService(intent)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start background service: ${e.message}")
            }
        }

        fun stopService(context: Context) {
            try {
                val intent = Intent(context, AapatMitraBackgroundDispatcherService::class.java)
                context.stopService(intent)
            } catch (_: Exception) {}
        }
    }
}
