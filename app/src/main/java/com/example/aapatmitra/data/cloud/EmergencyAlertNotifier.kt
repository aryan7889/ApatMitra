package com.example.aapatmitra.data.cloud

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.example.aapatmitra.DriverActivity
import com.example.aapatmitra.MainActivity
import com.example.aapatmitra.R
import com.example.aapatmitra.model.EmergencyBroadcastRequest

/**
 * System Notification Manager for Emergency Dispatch Alerts & Background Service.
 * Delivers Heads-up System Notifications with pure ambulance siren sound, vibration,
 * quick action buttons, and background monitoring status.
 */
object EmergencyAlertNotifier {

    const val CHANNEL_ID = "emergency_dispatch_ambulance_v3"
    const val NOTIFICATION_ID = 91108
    const val ACTION_ACCEPT_DISPATCH = "com.example.aapatmitra.ACTION_ACCEPT_DISPATCH"
    const val ACTION_DECLINE_DISPATCH = "com.example.aapatmitra.ACTION_DECLINE_DISPATCH"
    const val EXTRA_REQUEST_ID = "extra_request_id"

    const val ANGEL_CHANNEL_ID = "angel_network_alerts_channel_v3"
    const val ANGEL_NOTIFICATION_BASE_ID = 88000
    const val EXTRA_ANGEL_ID = "extra_angel_id"
    const val EXTRA_OPEN_ANGEL_ASSISTANCE = "extra_open_angel_assistance"
    const val EXTRA_OPEN_ANGEL_PORTAL = "extra_open_angel_portal"

    const val CITIZEN_STATUS_CHANNEL_ID = "citizen_dispatch_status_v3"
    const val CITIZEN_NOTIFICATION_ID = 91109

    const val BG_SERVICE_CHANNEL_ID = "aapatmitra_background_dispatch_service_v3"
    const val BG_SERVICE_NOTIFICATION_ID = 10801

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // 1. Driver High-Priority Emergency Siren SOS Channel
            val driverChannel = NotificationChannel(
                CHANNEL_ID,
                "Emergency Dispatch SOS",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "High priority dispatch alerts for on-duty ambulance drivers"
                enableLights(true)
                lightColor = Color.RED
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 150, 500, 150, 800, 200)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                setSound(null, null) // AudioTrack plays pure ambulance siren without default alarm collision
            }

            // 2. Angel Guardian Alert Channel
            val angelChannel = NotificationChannel(
                ANGEL_CHANNEL_ID,
                "Angel Guardian Emergency Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical real-time alerts sent to family emergency contacts and angels"
                enableLights(true)
                lightColor = Color.MAGENTA
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 400, 200, 400, 200, 600)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }

            // 3. Citizen Live Dispatch Status Channel
            val citizenChannel = NotificationChannel(
                CITIZEN_STATUS_CHANNEL_ID,
                "Ambulance Dispatch & Tracking Updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Real-time updates on assigned ambulance arrival and route progress"
                enableLights(true)
                lightColor = Color.CYAN
                enableVibration(true)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }

            // 4. Background Persistent Dispatch Service Channel
            val bgServiceChannel = NotificationChannel(
                BG_SERVICE_CHANNEL_ID,
                "24x7 Emergency Guard Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps AapatMitra connected in the background to deliver instant emergency notifications"
                setShowBadge(false)
                lockscreenVisibility = NotificationCompat.VISIBILITY_SECRET
            }

            notificationManager.createNotificationChannel(driverChannel)
            notificationManager.createNotificationChannel(angelChannel)
            notificationManager.createNotificationChannel(citizenChannel)
            notificationManager.createNotificationChannel(bgServiceChannel)
        }
    }

    fun triggerCitizenDispatchUpdateNotification(
        context: Context,
        title: String,
        message: String,
        requestId: String? = null
    ) {
        createNotificationChannel(context)

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (!requestId.isNullOrBlank()) {
                putExtra(EXTRA_REQUEST_ID, requestId)
            }
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            (requestId ?: "citizen_update").hashCode(),
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(context, CITIZEN_STATUS_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .setColor(0xFF0284C7.toInt())

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(CITIZEN_NOTIFICATION_ID, notificationBuilder.build())
        }
    }

    fun triggerIncomingAngelRequestNotification(
        context: Context,
        senderName: String,
        senderPhone: String,
        relation: String,
        requestId: String
    ) {
        createNotificationChannel(context)

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_REQUEST_ID, requestId)
            putExtra(EXTRA_OPEN_ANGEL_PORTAL, true)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            requestId.hashCode(),
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bigText = """
            🛡️ NEW GUARDIAN ANGEL INVITATION:
            👤 From: $senderName ($senderPhone)
            🤝 Role: $relation
            👉 Tap to Open Angel Network and Accept / Decline this emergency guardian link.
        """.trimIndent()

        val notificationBuilder = NotificationCompat.Builder(context, ANGEL_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🛡️ New Angel Invitation: $senderName")
            .setContentText("Wants to link with you as emergency $relation")
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .setColor(0xFF7C3AED.toInt())

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val notifId = ANGEL_NOTIFICATION_BASE_ID + (requestId.hashCode() % 1000).let { if (it < 0) -it else it }
            notificationManager.notify(notifId, notificationBuilder.build())
        }
    }

    fun triggerAngelEmergencyAlert(context: Context, angel: com.example.aapatmitra.model.AngelContact, request: EmergencyBroadcastRequest) {
        createNotificationChannel(context)

        // Open MainActivity and pop up Angel Assistance Form
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_REQUEST_ID, request.requestId)
            putExtra(EXTRA_ANGEL_ID, angel.id)
            putExtra(EXTRA_OPEN_ANGEL_ASSISTANCE, true)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            angel.id.hashCode(),
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val languageNote = if (angel.preferredLanguage.isNotBlank() && angel.preferredLanguage != "English") {
            " [Lang: ${angel.preferredLanguage}]"
        } else ""

        val bigText = """
            🚨 SOS TRIGGERED by your loved one: ${request.patientName}
            📍 Real GPS Location: ${request.pickupAddress}
            🏥 Route Target: ${request.destinationHospital.name}
            ⚡ Preference: ${angel.notificationPreference}$languageNote
            👉 Tap here to open Emergency Details & Submit Angel Assistance Coordination.
        """.trimIndent()

        val notificationBuilder = NotificationCompat.Builder(context, ANGEL_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🛡️ ANGEL ALERT: SOS for ${request.patientName}")
            .setContentText("Emergency at ${request.pickupAddress}")
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .setColor(0xFF7C3AED.toInt())

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val notifId = ANGEL_NOTIFICATION_BASE_ID + (angel.id.hashCode() % 1000).let { if (it < 0) -it else it }
            notificationManager.notify(notifId, notificationBuilder.build())
        }
    }

    fun triggerDriverEmergencyAlert(context: Context, request: EmergencyBroadcastRequest) {
        createNotificationChannel(context)

        // 1. Start continuous audible pure ambulance siren & vibration
        EmergencySirenPlayer.startSiren(context)

        // 2. Open Driver Activity intent
        val contentIntent = Intent(context, DriverActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_REQUEST_ID, request.requestId)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 3. Accept action intent
        val acceptIntent = Intent(context, EmergencyNotificationReceiver::class.java).apply {
            action = ACTION_ACCEPT_DISPATCH
            putExtra(EXTRA_REQUEST_ID, request.requestId)
        }
        val acceptPendingIntent = PendingIntent.getBroadcast(
            context,
            1,
            acceptIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 4. Decline action intent
        val declineIntent = Intent(context, EmergencyNotificationReceiver::class.java).apply {
            action = ACTION_DECLINE_DISPATCH
            putExtra(EXTRA_REQUEST_ID, request.requestId)
        }
        val declinePendingIntent = PendingIntent.getBroadcast(
            context,
            2,
            declineIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bigText = """
            🚨 PATIENT: ${request.patientName} (${request.bloodGroup}, ${request.patientAge}y)
            📍 PICKUP: ${request.pickupAddress}
            🏥 HOSPITAL: ${request.destinationHospital.name}
            ⚠️ SEVERITY: ${request.severity}
            💰 INCENTIVE: ₹300 per accepted mission
            Tap ACCEPT to claim this dispatch.
        """.trimIndent()

        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🚨 LIVE SOS DISPATCH: ${request.patientName}")
            .setContentText("Emergency pickup at ${request.pickupAddress}")
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(contentPendingIntent)
            .setFullScreenIntent(contentPendingIntent, true)
            .setAutoCancel(true)
            .setOngoing(true)
            .setVibrate(longArrayOf(0, 500, 150, 500, 150, 800, 200))
            .setColor(0xFFDC2626.toInt())
            .addAction(
                android.R.drawable.ic_media_play,
                "✅ ACCEPT (+₹300)",
                acceptPendingIntent
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "❌ PASS / DECLINE",
                declinePendingIntent
            )

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(NOTIFICATION_ID, notificationBuilder.build())
        }
    }

    fun stopAlert(context: Context) {
        EmergencySirenPlayer.stopSiren(context)
        try {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(NOTIFICATION_ID)
        } catch (_: Exception) {}
    }
}
