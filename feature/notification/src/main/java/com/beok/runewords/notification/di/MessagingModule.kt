package com.beok.runewords.notification.di

import com.google.firebase.Firebase
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.messaging
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal class MessagingModule {

    @Provides
    @Singleton
    fun providesFirebaseMessaging(): FirebaseMessaging = Firebase.messaging
}
