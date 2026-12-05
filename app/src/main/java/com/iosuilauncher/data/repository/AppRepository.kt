package com.iosuilauncher.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import com.iosuilauncher.data.dao.AppDao
import com.iosuilauncher.data.database.AppDatabase
import com.iosuilauncher.data.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

class AppRepository @javax.inject.Inject constructor(
    private val context: Context,
    private val appDao: AppDao
) {
    private val packageManager: PackageManager = context.packageManager
    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    val apps = _apps

    init {
        observeApps()
    }

    private fun observeApps() {
        kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
            appDao.getAllApps().collect { appList ->
                _apps.value = appList
            }
        }
    }

    suspend fun refreshApps() = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos: List<ResolveInfo> = packageManager.queryIntentActivities(intent, 0)

        val newApps = resolveInfos.map { resolveInfo ->
            val activityInfo = resolveInfo.activityInfo
            val packageName = activityInfo.packageName
            try {
                val packageInfo = packageManager.getPackageInfo(packageName, 0)
                AppInfo.fromPackageInfo(packageInfo, packageManager)
            } catch (e: Exception) {
                AppInfo(
                    packageName = packageName,
                    label = resolveInfo.loadLabel(packageManager).toString(),
                    isSystemApp = (activityInfo.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                )
            }
        }.filter { it.label.isNotBlank() }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }

        val existingApps = appDao.getAllAppsSync().associateBy { it.packageName }
        val updatedApps = newApps.mapIndexed { index, app ->
            val existing = existingApps[app.packageName]
            app.copy(
                position = existing?.position ?: index,
                pageIndex = existing?.pageIndex ?: 0,
                folderId = existing?.folderId,
                isHidden = existing?.isHidden ?: false,
                lastUsed = existing?.lastUsed ?: 0
            )
        }

        appDao.insertAll(updatedApps)

        val newPackageNames = newApps.map { it.packageName }.toSet()
        existingApps.keys.filterNot { it in newPackageNames }.forEach { packageName ->
            appDao.delete(packageName)
        }
    }

    suspend fun launchApp(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        } ?: return
        context.startActivity(intent)
        appDao.updateLastUsed(packageName, System.currentTimeMillis())
    }

    fun getAppsByPage(pageIndex: Int) = appDao.getAppsByPage(pageIndex)
    fun getAppsInFolder(folderId: String) = appDao.getAppsInFolder(folderId)
    fun searchApps(query: String) = appDao.searchApps("%$query%")
    fun getRecentApps(limit: Int = 4) = appDao.getRecentApps(limit)
    suspend fun getMaxPageIndex(): Int = appDao.getMaxPageIndex() ?: 0
}