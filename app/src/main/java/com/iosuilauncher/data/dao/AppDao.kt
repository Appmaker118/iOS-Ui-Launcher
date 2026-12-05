package com.iosuilauncher.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.iosuilauncher.data.model.AppInfo
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(apps: List<AppInfo>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(app: AppInfo)

    @Update
    suspend fun update(app: AppInfo)

    @Query("DELETE FROM apps WHERE packageName = :packageName")
    suspend fun delete(packageName: String)

    @Query("SELECT * FROM apps WHERE isHidden = 0 ORDER BY pageIndex ASC, position ASC")
    fun getAllApps(): Flow<List<AppInfo>>

    @Query("SELECT * FROM apps WHERE isHidden = 0 ORDER BY pageIndex ASC, position ASC")
    suspend fun getAllAppsSync(): List<AppInfo>

    @Query("SELECT * FROM apps WHERE pageIndex = :pageIndex AND isHidden = 0 ORDER BY position ASC")
    fun getAppsByPage(pageIndex: Int): Flow<List<AppInfo>>

    @Query("SELECT * FROM apps WHERE folderId = :folderId AND isHidden = 0 ORDER BY position ASC")
    fun getAppsInFolder(folderId: String): Flow<List<AppInfo>>

    @Query("SELECT * FROM apps WHERE packageName = :packageName")
    suspend fun getApp(packageName: String): AppInfo?

    @Query("SELECT * FROM apps WHERE isSystemApp = 0 AND isHidden = 0 ORDER BY lastUsed DESC LIMIT :limit")
    fun getRecentApps(limit: Int): Flow<List<AppInfo>>

    @Query("SELECT * FROM apps WHERE label LIKE :query AND isHidden = 0 ORDER BY lastUsed DESC")
    fun searchApps(query: String): Flow<List<AppInfo>>

    @Query("SELECT MAX(pageIndex) FROM apps WHERE isHidden = 0")
    suspend fun getMaxPageIndex(): Int?

    @Query("UPDATE apps SET lastUsed = :timestamp WHERE packageName = :packageName")
    suspend fun updateLastUsed(packageName: String, timestamp: Long)

    @Query("UPDATE apps SET folderId = :folderId, position = :position, pageIndex = :pageIndex WHERE packageName = :packageName")
    suspend fun moveApp(packageName: String, folderId: String?, position: Int, pageIndex: Int)
}