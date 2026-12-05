package com.iosuilauncher.service

import android.content.Context
import android.content.Intent
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.DisconnectCause
import android.telecom.TelecomManager
import android.util.Log
import com.iosuilauncher.island.DynamicIslandView
import com.iosuilauncher.overlay.OverlayService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TelecomCallbackService : CallScreeningService() {

    @Inject lateinit var overlayService: OverlayService
    private val scope = CoroutineScope(Dispatchers.Main)
    private var currentCall: Call? = null

    override fun onScreenCall(details: android.telecom.Call.Details) {
        super.onScreenCall(details)
        val name = details.handle?.let { if (it.scheme == "tel") it.schemeSpecificPart else it.toString() } ?: "Unknown"
        scope.launch { overlayService.updateDynamicIsland(DynamicIslandView.IslandState.EXPANDED) }
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        currentCall = call
        call.registerCallback(callCallback)
        scope.launch { overlayService.updateDynamicIsland(DynamicIslandView.IslandState.EXPANDED) }
    }

    private val callCallback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            super.onStateChanged(call, state)
            scope.launch {
                if (state == Call.STATE_DISCONNECTED) overlayService.updateDynamicIsland(DynamicIslandView.IslandState.HIDDEN)
            }
        }
        override fun onDisconnected(call: Call, cause: DisconnectCause) {
            super.onDisconnected(call, cause)
            scope.launch { overlayService.updateDynamicIsland(DynamicIslandView.IslandState.HIDDEN) }
        }
    }

    companion object {
        fun requestPermission(context: Context) {
            val tm = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
            if (tm.defaultDialerPackage != context.packageName) {
                Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).also {
                    it.putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, context.packageName)
                    it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(it)
                }
            }
        }
    }
}