package com.example.aapatmitra.data.cloud

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.aapatmitra.DriverActivity
import com.example.aapatmitra.model.DispatchStatus
import com.example.aapatmitra.model.EmergencyDispatcherHub

/**
 * BroadcastReceiver for handling Emergency Dispatch Notification actions
 * directly from the Android System Notification Shade.
 */
class EmergencyNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val requestId = intent.getStringExtra(EmergencyAlertNotifier.EXTRA_REQUEST_ID)
            ?: EmergencyDispatcherHub.activeEmergencyBroadcast.value?.requestId

        Log.d("EmergencyReceiver", "Received notification action: $action for req: $requestId")

        when (action) {
            EmergencyAlertNotifier.ACTION_ACCEPT_DISPATCH -> {
                // 1. Stop siren and cancel notification
                EmergencyAlertNotifier.stopAlert(context)

                // 2. Perform driver acceptance in dispatcher hub & cloud
                val driver = EmergencyDispatcherHub.activeDriver.value
                val req = EmergencyDispatcherHub.activeEmergencyBroadcast.value
                if (req != null) {
                    EmergencyDispatcherHub.activeEmergencyBroadcast.value = req.copy(
                        status = "ACCEPTED",
                        assignedDriverId = driver.driverId,
                        assignedAmbulanceId = driver.ambulance.vehicleNo
                    )
                }
                EmergencyDispatcherHub.dispatchStatus.value = DispatchStatus.DRIVER_ASSIGNED
                EmergencyDispatcherHub.isEmergencyActive.value = true

                CloudDispatcherService.acceptEmergencyOnCloud(driver, requestId)

                // 3. Open Driver Activity in foreground
                val launchIntent = Intent(context, DriverActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                context.startActivity(launchIntent)
            }

            EmergencyAlertNotifier.ACTION_DECLINE_DISPATCH -> {
                // 1. Stop siren, stop vibration, and clear notification
                EmergencyAlertNotifier.stopAlert(context)

                // 2. Mark this emergency request as passed/dismissed so it disappears from this driver's app
                if (!requestId.isNullOrBlank()) {
                    EmergencyDispatcherHub.passedRequestIds.value = EmergencyDispatcherHub.passedRequestIds.value + requestId
                    CloudDispatcherService.markRequestPassedLocally(requestId)
                }

                // 3. Clear active emergency broadcast from Driver state
                EmergencyDispatcherHub.activeEmergencyBroadcast.value = null
                EmergencyDispatcherHub.isEmergencyActive.value = false
                EmergencyDispatcherHub.dispatchStatus.value = DispatchStatus.IDLE
                EmergencyDispatcherHub.activeAmbulance.value = null
            }
        }
    }
}
