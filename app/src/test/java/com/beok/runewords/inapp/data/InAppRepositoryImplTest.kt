package com.beok.runewords.inapp.data

import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

internal class InAppRepositoryImplTest {

    @Test
    fun `원격 설정에서 강제 업데이트 버전을 읽으면_성공으로 전달한다`() = runTest {
        val repository = InAppRepositoryImpl(remoteConfigService = service { "3.10.0" })

        assertEquals(
            expected = Result.success("3.10.0"),
            actual = repository.fetchForceUpdateVersion()
        )
    }

    @Test
    fun `원격 설정을 읽지 못하면_예외를 실패로 감싼다`() = runTest {
        val repository =
            InAppRepositoryImpl(remoteConfigService = service { throw IllegalStateException() })

        assertIs<IllegalStateException>(repository.fetchForceUpdateVersion().exceptionOrNull())
    }

    private fun service(version: () -> String) = object : InAppRemoteConfigService {
        override suspend fun fetchForceUpdateVersion(): String = version()
    }
}
