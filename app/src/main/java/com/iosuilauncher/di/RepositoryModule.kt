package com.iosuilauncher.di

import com.iosuilauncher.data.repository.AppRepository
import com.iosuilauncher.data.repository.FolderRepository
import com.iosuilauncher.data.repository.NotificationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    @Provides fun provideAppRepository(r: AppRepository): AppRepository = r
    @Provides fun provideFolderRepository(r: FolderRepository): FolderRepository = r
    @Provides fun provideNotificationRepository(r: NotificationRepository): NotificationRepository = r
}