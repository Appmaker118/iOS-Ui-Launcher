package com.iosuilauncher.service

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.iosuilauncher.data.model.NotificationItem
import com.iosuilauncher.data.repository.NotificationRepository
import com.iosuilauncher.overlay.OverlayService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NotificationListener : NotificationListenerService() {

    @Inject lateinit var repo: NotificationRepository
    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d("NotifListener", "Connected")
        currentNotificationList?.forEach { scope.launch { process(it) } }
        notifyOverlay()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        Log.d("NotifListener", "Disconnected")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        super.onNotificationPosted(sbn)
        scope.launch { process(sbn) }
        notifyOverlay()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        super.onNotificationRemoved(sbn)
        scope.launch { repo.dismiss(sbn.key) }
        notifyOverlay()
    }

    private fun process(sbn: StatusBarNotification) {
        val n = NotificationItem.fromStatusBarNotification(sbn)
        val appName = try { packageManager.getApplicationLabel(packageManager.getApplicationInfo(sbn.packageName, 0)).toString() } catch (e: Exception) { sbn.packageName }
        repo.add(n.copy(appName = appName))
    }

    private fun notifyOverlay() {
        startService(Intent(this, OverlayService::class.java).apply { action = OverlayService.ACTION_UPDATE_STATUS_BAR })
    }

    companion object {
        fun isEnabled(context: Context): Boolean {
            val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: ""
            return enabled.contains(android.content.ComponentName(context, NotificationListener::class.java).flattenToString())
        }
        fun requestPermission(context: Context) {
            Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS").apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }.also { context.startActivity(it) }
        }
    }
}