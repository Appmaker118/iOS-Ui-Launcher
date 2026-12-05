package com.iosuilauncher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.util.Log
import com.iosuilauncher.overlay.OverlayService

class BatteryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BATTERY_CHANGED -> {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 100)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                val pct = (level * 100 / scale)
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
                val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
                Log.d("BatteryReceiver", "Battery: $pct%, charging: $charging")
                context.startService(Intent(context, OverlayService::class.java).apply {
                    action = OverlayService.ACTION_UPDATE_STATUS_BAR
                    putExtra("time", java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date()))
                    putExtra("battery", pct)
                    putExtra("charging", charging)
                    putExtra("signal", 4)
                    putExtra("wifi", true)
                    putExtra("bluetooth", true)
                })
            }
            Intent.ACTION_BATTERY_LOW -> Log.d("BatteryReceiver", "Battery low")
            Intent.ACTION_BATTERY_OKAY -> Log.d("BatteryReceiver", "Battery okay")
        }
    }
}