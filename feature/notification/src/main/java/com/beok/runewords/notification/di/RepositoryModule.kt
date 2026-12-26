package com.beok.runewords.notification.di

import com.beok.runewords.notification.data.SeasonNotificationRepositoryImpl
import com.beok.runewords.notification.domain.SeasonNotificationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindsSeasonNotificationRepository(
        impl: SeasonNotificationRepositoryImpl
    ): SeasonNotificationRepository
}
