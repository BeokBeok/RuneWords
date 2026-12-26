package com.beok.runewords.notification.presentation

import androidx.lifecycle.SavedStateHandle
import com.beok.runewords.common.test.MainCoroutineTestExtension
import com.beok.runewords.notification.R
import com.beok.runewords.notification.SeasonNotifier
import com.beok.runewords.notification.domain.SeasonNotificationRepository
import com.beok.runewords.notification.domain.SeasonNotificationSettings
import com.beok.runewords.notification.presentation.NotificationContract.Effect
import com.beok.runewords.notification.presentation.NotificationContract.Notice
import com.beok.runewords.notification.presentation.NotificationContract.State
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MainCoroutineTestExtension::class)
internal class NotificationViewModelTest {

    private val settings = MutableStateFlow(
        SeasonNotificationSettings(isEnabled = false, isSuggestionVisible = false)
    )
    private var hasDenied = false
    private val repository: SeasonNotificationRepository = mockk(relaxed = true) {
        every { settings } returns this@NotificationViewModelTest.settings
        every { hasDeniedPermission } answers { hasDenied }
        every { recordPermissionDenial() } answers { hasDenied = true }
        every { enable() } answers { setEnabled(true) }
        every { disable() } answers { setEnabled(false) }
    }
    private val notifier: SeasonNotifier = mockk()

    private fun setEnabled(isEnabled: Boolean) {
        settings.value = settings.value.copy(isEnabled = isEnabled)
    }

    private fun setDevice(
        isAppAllowed: Boolean,
        isChannelBlocked: Boolean = false,
        canRequestPermission: Boolean = false
    ) {
        every { notifier.isAppAllowed } returns isAppAllowed
        every { notifier.isChannelBlocked } returns isChannelBlocked
        every { notifier.canRequestPermission } returns canRequestPermission
    }

    private fun viewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) =
        NotificationViewModel(savedStateHandle, repository, notifier)

    @Test
    fun `권한이 있으면_바로 켜고 알린다`() = runTest {
        setDevice(isAppAllowed = true)
        val viewModel = viewModel()

        viewModel.onSwitchChange(isOn = true)

        assertEquals(State(isEnabled = true), viewModel.state.value)
        assertEquals(
            Effect.ShowMessage(R.string.notification_enabled),
            viewModel.effect.first()
        )
    }

    @Test
    fun `권한이 없으면_요청하고 허용하면 켠다`() = runTest {
        setDevice(isAppAllowed = false, canRequestPermission = true)
        val viewModel = viewModel()

        viewModel.onSwitchChange(isOn = true)
        assertEquals(State(isEnabled = false), viewModel.state.value)
        assertEquals(Effect.RequestPermission, viewModel.effect.first())

        setDevice(isAppAllowed = true)
        viewModel.onPermissionResult(isGranted = true, canAskAgain = false)
        assertEquals(State(isEnabled = true), viewModel.state.value)
    }

    @Test
    fun `첫 번째 거부는 권한 안내를_두 번째 거부는 기기 설정 안내를 보여준다`() {
        setDevice(isAppAllowed = false, canRequestPermission = true)
        val viewModel = viewModel()

        viewModel.onPermissionResult(isGranted = false, canAskAgain = true)
        assertEquals(State(false, Notice.PermissionDenied), viewModel.state.value)

        viewModel.onPermissionResult(isGranted = false, canAskAgain = false)
        assertEquals(State(false, Notice.AppBlocked), viewModel.state.value)
    }

    @Test
    fun `처음에 선택 없이 대화상자를 닫으면_권한 안내를 보여준다`() {
        setDevice(isAppAllowed = false, canRequestPermission = true)
        val viewModel = viewModel()

        viewModel.onPermissionResult(isGranted = false, canAskAgain = false)

        assertEquals(State(false, Notice.PermissionDenied), viewModel.state.value)
    }

    @Test
    fun `권한을 요청할 수 없는데 앱 알림이 꺼져 있으면_기기 설정 안내를 보여준다`() {
        setDevice(isAppAllowed = false)
        val viewModel = viewModel()

        viewModel.onSwitchChange(isOn = true)
        assertEquals(State(false, Notice.AppBlocked), viewModel.state.value)

        // 설정에서 그대로 돌아오면 안내를 유지하고, 허용하고 돌아오면 안내를 숨긴다.
        viewModel.refresh()
        assertEquals(State(false, Notice.AppBlocked), viewModel.state.value)
        setDevice(isAppAllowed = true)
        viewModel.refresh()
        assertEquals(State(isEnabled = false), viewModel.state.value)
    }

    @Test
    fun `켜진 뒤 기기 설정에서 끄면_스위치는 켜 두고 안내를 보여준다`() {
        setEnabled(true)
        setDevice(isAppAllowed = true, isChannelBlocked = true)
        val viewModel = viewModel()

        viewModel.refresh()
        assertEquals(State(true, Notice.ChannelBlocked), viewModel.state.value)

        setDevice(isAppAllowed = false)
        viewModel.refresh()
        assertEquals(State(true, Notice.AppBlocked), viewModel.state.value)

        setDevice(isAppAllowed = true)
        viewModel.refresh()
        assertEquals(State(isEnabled = true), viewModel.state.value)
    }

    @Test
    fun `스위치를 끄면_구독을 끊고 알린다`() = runTest {
        setEnabled(true)
        setDevice(isAppAllowed = true)
        val viewModel = viewModel()

        viewModel.onSwitchChange(isOn = false)

        verify(exactly = 1) { repository.disable() }
        assertEquals(State(isEnabled = false), viewModel.state.value)
        assertEquals(
            Effect.ShowMessage(R.string.notification_disabled),
            viewModel.effect.first()
        )
    }

    @Test
    fun `제안 카드로 들어오면_켜는 흐름을 한 번만 시작한다`() {
        setDevice(isAppAllowed = true)
        val savedStateHandle = SavedStateHandle(mapOf("enable" to true))

        viewModel(savedStateHandle)
        viewModel(savedStateHandle)

        verify(exactly = 1) { repository.enable() }
    }
}
