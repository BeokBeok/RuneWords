package com.beok.runewords.notification.presentation.navigation

import kotlinx.serialization.Serializable

/** [enable]이 true면 화면을 열자마자 스위치를 켜는 흐름을 시작한다. */
@Serializable
data class Notification(val enable: Boolean = false)
