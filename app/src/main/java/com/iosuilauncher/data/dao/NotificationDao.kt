package com.iosuilauncher.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.iosuilauncher.data.model.NotificationItem
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(n: NotificationItem)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ns: List<NotificationItem>)
    @Update
    suspend fun update(n: NotificationItem)
    @Query("DELETE FROM notifications WHERE key = :key")
    suspend fun delete(key: String)
    @Query("DELETE FROM notifications WHERE packageName = :pkg")
    suspend fun deleteByPackage(pkg: String)
    @Query("DELETE FROM notifications WHERE timestamp < :t")
    suspend fun deleteOld(t: Long)
    @Query("SELECT * FROM notifications WHERE isDismissed = 0 ORDER BY timestamp DESC")
    fun getActive(): Flow<List<NotificationItem>>
    @Query("SELECT * FROM notifications WHERE isDismissed = 0 AND isOngoing = 1 ORDER BY timestamp DESC")
    fun getOngoing(): Flow<List<NotificationItem>>
    @Query("SELECT * FROM notifications WHERE isDismissed = 0 AND isOngoing = 0 ORDER BY timestamp DESC")
    fun getRecent(): Flow<List<NotificationItem>>
    @Query("SELECT * FROM notifications WHERE groupKey = :gk AND isDismissed = 0 ORDER BY timestamp DESC")
    fun getGrouped(gk: String): Flow<List<NotificationItem>>
    @Query("SELECT * FROM notifications WHERE key = :key")
    suspend fun get(key: String): NotificationItem?
    @Query("SELECT COUNT(*) FROM notifications WHERE isDismissed = 0")
    suspend fun getUnreadCount(): Int
    @Query("UPDATE notifications SET isDismissed = 1 WHERE key = :key")
    suspend fun dismiss(key: String)
    @Query("UPDATE notifications SET isDismissed = 1 WHERE packageName = :pkg")
    suspend fun dismissAll(pkg: String)
    @Query("SELECT DISTINCT groupKey FROM notifications WHERE isGroup = 1 AND isDismissed = 0")
    suspend fun getGroupKeys(): List<String>
}