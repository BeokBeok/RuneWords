package com.beok.runewords.notification.presentation

import androidx.annotation.StringRes

internal object NotificationContract {

    data class State(val isEnabled: Boolean, val notice: Notice? = null)

    enum class Notice {
        PermissionDenied,
        AppBlocked,
        ChannelBlocked
    }

    sealed interface Effect {
        data object RequestPermission : Effect
        data class ShowMessage(@StringRes val textResID: Int) : Effect
    }
}
