package com.beok.runewords.navigation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class ScreenNameTest {

    @Test
    fun `경로에서 패키지와 인자를 빼고_화면 이름만 남긴다`() {
        assertEquals("Home", screenName("com.beok.Home"))
        assertEquals("Combination", screenName("com.beok.Combination/{rune}"))
        assertEquals("Notification", screenName("com.beok.Notification?enable={enable}"))
    }
}
