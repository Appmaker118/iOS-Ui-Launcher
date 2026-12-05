package com.iosuilauncher.di

import android.content.Context
import androidx.room.Room
import com.iosuilauncher.data.database.AppDatabase
import com.iosuilauncher.data.dao.AppDao
import com.iosuilauncher.data.dao.FolderDao
import com.iosuilauncher.data.dao.NotificationDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideDatabase(@dagger.hilt.android.qualifiers.ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "ios_ui_launcher.db")
            .fallbackToDestructiveMigration().build()

    @Provides @Singleton
    fun provideAppDao(db: AppDatabase): AppDao = db.appDao()
    @Provides @Singleton
    fun provideFolderDao(db: AppDatabase): FolderDao = db.folderDao()
    @Provides @Singleton
    fun provideNotificationDao(db: AppDatabase): NotificationDao = db.notificationDao()
}