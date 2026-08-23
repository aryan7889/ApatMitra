package com.example.aapatmitra.data.cloud

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Boot completed receiver to automatically launch the background dispatcher service
 * when the device reboots, keeping SOS listening always active.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            Log.d("BootReceiver", "Device reboot detected - starting AapatMitra Background Dispatcher Service")
            AapatMitraBackgroundDispatcherService.startService(context)
        }
    }
}
