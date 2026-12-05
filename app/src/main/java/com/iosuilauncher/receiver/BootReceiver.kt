package com.iosuilauncher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.iosuilauncher.overlay.OverlayService
import com.iosuilauncher.service.MediaControllerService
import com.iosuilauncher.service.NotificationListener

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("BootReceiver", "Boot: ${intent.action}")
        val services = listOf(
            Intent(context, OverlayService::class.java),
            Intent(context, MediaControllerService::class.java)
        )
        services.forEach { if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) context.startForegroundService(it) else context.startService(it) }
        if (!NotificationListener.isEnabled(context)) Log.w("BootReceiver", "Notification listener not enabled")
    }
}