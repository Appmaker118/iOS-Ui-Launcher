package com.iosuilauncher.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.iosuilauncher.data.dao.AppDao
import com.iosuilauncher.data.dao.FolderDao
import com.iosuilauncher.data.dao.NotificationDao
import com.iosuilauncher.data.model.AppInfo
import com.iosuilauncher.data.model.FolderInfo
import com.iosuilauncher.data.model.NotificationItem
import com.iosuilauncher.data.model.AppCategory

@Database(
    entities = [AppInfo::class, FolderInfo::class, NotificationItem::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao
    abstract fun folderDao(): FolderDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "ios_ui_launcher.db")
                .fallbackToDestructiveMigration().build().also { INSTANCE = it }
        }
    }
}

class Converters {
    @androidx.room.TypeConverter
    fun fromCategory(c: AppCategory): String = c.name
    @androidx.room.TypeConverter
    fun toCategory(s: String): AppCategory = AppCategory.valueOf(s)
}