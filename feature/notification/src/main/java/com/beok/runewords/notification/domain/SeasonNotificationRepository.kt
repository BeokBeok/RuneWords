package com.beok.runewords.notification.domain

import kotlinx.coroutines.flow.StateFlow

interface SeasonNotificationRepository {

    val settings: StateFlow<SeasonNotificationSettings>

    val hasDeniedPermission: Boolean

    fun enable()

    fun disable()

    fun dismissSuggestion()

    fun recordDetailView()

    fun recordPermissionDenial()

    /** 화면 언어에 맞는 토픽을 구독한다. 언어가 바뀌었으면 이전 토픽을 끊는다. */
    fun syncTopic()
}
