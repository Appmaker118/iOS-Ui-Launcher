package com.iosuilauncher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.iosuilauncher.overlay.OverlayService

class ScreenReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_SCREEN_ON -> {
                Log.d("ScreenReceiver", "Screen ON")
                context.startService(Intent(context, OverlayService::class.java).apply { action = OverlayService.ACTION_SHOW_LOCK_SCREEN })
            }
            Intent.ACTION_SCREEN_OFF -> {
                Log.d("ScreenReceiver", "Screen OFF")
                context.startService(Intent(context, OverlayService::class.java).apply { action = OverlayService.ACTION_HIDE_LOCK_SCREEN })
            }
            Intent.ACTION_USER_PRESENT -> {
                Log.d("ScreenReceiver", "User unlocked")
                context.startService(Intent(context, OverlayService::class.java).apply { action = OverlayService.ACTION_HIDE_LOCK_SCREEN })
            }
        }
    }
}