package com.beok.runewords.inapp.data

import com.google.android.gms.tasks.TaskCompletionSource
import com.google.android.gms.tasks.Tasks
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import io.mockk.every
import io.mockk.mockk
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

internal class InAppRemoteConfigServiceImplTest {

    private val remoteConfig: FirebaseRemoteConfig = mockk {
        every { getString("key_force_update_version") } returns "3.10.0"
    }
    private val service = InAppRemoteConfigServiceImpl(remoteConfig)

    @Test
    fun `원격 설정을 받아오면_강제 업데이트 버전을 읽는다`() = runTest {
        every { remoteConfig.fetchAndActivate() } returns Tasks.forResult(true)

        assertEquals(expected = "3.10.0", actual = service.fetchForceUpdateVersion())
    }

    @Test
    fun `원격 설정 요청이 실패해도_마지막으로 받은 값을 읽는다`() = runTest {
        every { remoteConfig.fetchAndActivate() } returns
            Tasks.forException(FirebaseRemoteConfigException("fetch failed"))

        assertEquals(expected = "3.10.0", actual = service.fetchForceUpdateVersion())
    }

    @Test
    fun `원격 설정 요청이 끝나지 않아도_시간이 지나면 마지막으로 받은 값을 읽는다`() = runTest {
        every { remoteConfig.fetchAndActivate() } returns TaskCompletionSource<Boolean>().task

        assertEquals(expected = "3.10.0", actual = service.fetchForceUpdateVersion())
    }
}
