package com.iosuilauncher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkInfo
import android.net.wifi.WifiManager
import android.util.Log
import com.iosuilauncher.overlay.OverlayService

class ConnectivityReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ConnectivityManager.CONNECTIVITY_ACTION -> {
                val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
                val ni = cm.activeNetworkInfo
                updateStatusBar(context, ni?.isConnected == true)
            }
            WifiManager.WIFI_STATE_CHANGED_ACTION -> {
                val state = intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_UNKNOWN)
                updateStatusBar(context, state == WifiManager.WIFI_STATE_ENABLED)
            }
            android.bluetooth.BluetoothAdapter.ACTION_STATE_CHANGED -> {
                val state = intent.getIntExtra(android.bluetooth.BluetoothAdapter.EXTRA_STATE, android.bluetooth.BluetoothAdapter.ERROR)
                updateStatusBar(context, state == android.bluetooth.BluetoothAdapter.STATE_ON)
            }
        }
    }
    private fun updateStatusBar(context: Context, connected: Boolean) {
        context.startService(Intent(context, OverlayService::class.java).apply {
            action = OverlayService.ACTION_UPDATE_STATUS_BAR
            putExtra("time", java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date()))
            putExtra("battery", getBattery(context))
            putExtra("signal", 4)
            putExtra("wifi", connected)
            putExtra("bluetooth", true)
        })
    }
    private fun getBattery(context: Context): Int = context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))?.getIntExtra("level", 100) ?: 100
}