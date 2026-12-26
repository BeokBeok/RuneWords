package com.beok.runewords.notification.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.beok.runewords.notification.R
import com.beok.runewords.notification.SeasonNotifier
import com.beok.runewords.notification.domain.SeasonNotificationRepository
import com.beok.runewords.notification.presentation.NotificationContract.Effect
import com.beok.runewords.notification.presentation.NotificationContract.Notice
import com.beok.runewords.notification.presentation.NotificationContract.State
import com.beok.runewords.notification.presentation.navigation.Notification
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

@HiltViewModel
internal class NotificationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: SeasonNotificationRepository,
    private val notifier: SeasonNotifier
) : ViewModel() {

    private val _state = MutableStateFlow(State(isEnabled = repository.settings.value.isEnabled))
    val state: StateFlow<State> = _state.asStateFlow()

    private val _effect: Channel<Effect> = Channel(Channel.BUFFERED)
    val effect: Flow<Effect> = _effect.receiveAsFlow()

    init {
        val enableKey = Notification::enable.name
        if (savedStateHandle.get<Boolean>(enableKey) == true) {
            // 프로세스가 다시 만들어져도 켜는 흐름을 한 번만 시작한다.
            savedStateHandle[enableKey] = false
            onSwitchChange(isOn = true)
        }
    }

    /** 기기 설정은 앱 밖에서 바뀌므로 화면으로 돌아올 때마다 확인한다. */
    fun refresh() {
        val isEnabled = repository.settings.value.isEnabled
        val notice = when {
            !notifier.isAppAllowed ->
                if (isEnabled) Notice.AppBlocked else _state.value.notice

            isEnabled && notifier.isChannelBlocked -> Notice.ChannelBlocked
            else -> null
        }
        _state.value = State(isEnabled = isEnabled, notice = notice)
    }

    fun onSwitchChange(isOn: Boolean) {
        when {
            !isOn -> {
                repository.disable()
                _state.value = State(isEnabled = false)
                _effect.trySend(Effect.ShowMessage(R.string.notification_disabled))
            }

            notifier.isAppAllowed -> enable()
            notifier.canRequestPermission -> _effect.trySend(Effect.RequestPermission)
            else -> _state.value = State(isEnabled = false, notice = Notice.AppBlocked)
        }
    }

    fun onPermissionResult(isGranted: Boolean, canAskAgain: Boolean) {
        if (isGranted) {
            enable()
            return
        }
        // 선택 없이 대화상자를 닫아도 canAskAgain이 false다. 그래서 처음이면 막힌 것으로 보지 않는다.
        val isBlocked = !canAskAgain && repository.hasDeniedPermission
        repository.recordPermissionDenial()
        _state.value = State(
            isEnabled = false,
            notice = if (isBlocked) Notice.AppBlocked else Notice.PermissionDenied
        )
    }

    private fun enable() {
        repository.enable()
        refresh()
        // 채널이 꺼져 있으면 알림이 오지 않으므로 안내만 보여준다.
        if (_state.value.notice == null) {
            _effect.trySend(Effect.ShowMessage(R.string.notification_enabled))
        }
    }
}
