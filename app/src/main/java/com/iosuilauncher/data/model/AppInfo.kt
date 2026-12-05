package com.iosuilauncher.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "apps")
data class AppInfo(
    @PrimaryKey
    val packageName: String,
    val label: String,
    val iconResource: String? = null,
    val isSystemApp: Boolean = false,
    val isHidden: Boolean = false,
    val folderId: String? = null,
    val position: Int = 0,
    val pageIndex: Int = 0,
    val lastUsed: Long = 0,
    val installTime: Long = System.currentTimeMillis()
) {
    companion object {
        fun fromPackageInfo(info: android.content.pm.PackageInfo, pm: android.content.pm.PackageManager): AppInfo {
            val appInfo = info.applicationInfo
            val label = appInfo.loadLabel(pm).toString()
            val isSystem = (appInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
            return AppInfo(
                packageName = info.packageName,
                label = label,
                iconResource = "${info.packageName}:${appInfo.icon}",
                isSystemApp = isSystem,
                installTime = info.firstInstallTime
            )
        }
    }
}