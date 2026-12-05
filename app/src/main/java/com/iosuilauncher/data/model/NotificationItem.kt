package com.iosuilauncher.data.model

import android.graphics.drawable.Icon
import android.service.notification.StatusBarNotification
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "notifications")
data class NotificationItem(
    @PrimaryKey
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val bigText: String? = null,
    val icon: String? = null,
    val largeIcon: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isOngoing: Boolean = false,
    val isDismissed: Boolean = false,
    val isGroup: Boolean = false,
    val groupKey: String? = null,
    val category: String = "other",
    val priority: Int = 0,
    val actions: List<NotificationAction> = emptyList(),
    val remoteInputLabels: List<String> = emptyList(),
    val people: List<String> = emptyList(),
    val channelId: String = "",
    val color: Int = 0,
    val colorized: Boolean = false,
    val mediaSessionToken: String? = null
) {
    companion object {
        fun fromStatusBarNotification(sbn: StatusBarNotification): NotificationItem {
            val n = sbn.notification
            val ex = n.extras
            val title = ex.getCharSequence(android.app.Notification.EXTRA_TITLE)?.toString() ?: ""
            val text = ex.getCharSequence(android.app.Notification.EXTRA_TEXT)?.toString() ?: ""
            val bigText = ex.getCharSequence(android.app.Notification.EXTRA_BIG_TEXT)?.toString()
            val icon = n.smallIcon?.let { iconToBase64(it) }
            val largeIcon = ex.getParcelable<Icon>(android.app.Notification.EXTRA_LARGE_ICON)?.let { iconToBase64(it) }
            val actions = n.actions.map { a -> NotificationAction(a.title.toString(), a.actionIntent?.toString() ?: "", a.icon?.let { iconToBase64(it) }) }
            val remoteInputs = n.actions.flatMap { it.remoteInputs }.map { it.label.toString() }
            return NotificationItem(
                key = sbn.key,
                packageName = sbn.packageName,
                appName = sbn.packageName,
                title = title,
                text = text,
                bigText = bigText,
                icon = icon,
                largeIcon = largeIcon,
                timestamp = sbn.postTime,
                isOngoing = (n.flags and android.app.Notification.FLAG_ONGOING_EVENT) != 0,
                isGroup = (n.flags and android.app.Notification.FLAG_GROUP_SUMMARY) != 0,
                groupKey = n.groupKey,
                category = n.category ?: "other",
                priority = n.priority,
                actions = actions,
                remoteInputLabels = remoteInputs,
                people = n.people.toList(),
                channelId = n.channelId ?: "",
                color = n.color,
                colorized = n.colorized,
                mediaSessionToken = n.getMediaSession()?.toString()
            )
        }
        private fun iconToBase64(icon: Icon): String = try {
            val bmp = icon.toBitmap()
            val os = java.io.ByteArrayOutputStream()
            bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, os)
            android.util.Base64.encodeToString(os.toByteArray(), android.util.Base64.NO_WRAP)
        } catch (e: Exception) { "" }
    }
}

@Serializable
data class NotificationAction(
    val title: String,
    val actionIntent: String,
    val icon: String? = null
)

@Serializable
data class GroupedNotifications(
    val groupKey: String,
    val summary: NotificationItem,
    val children: List<NotificationItem>
) {
    val unreadCount: Int get() = children.count { !it.isDismissed }
}