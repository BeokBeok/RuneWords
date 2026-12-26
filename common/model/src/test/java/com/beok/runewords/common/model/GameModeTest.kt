package com.beok.runewords.common.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class GameModeTest {

    @Test
    fun `모드 값이 있으면_해당 모드로 바꾼다`() {
        assertEquals(GameMode.STANDARD, GameMode.from("standard"))
        assertEquals(GameMode.LADDER, GameMode.from("ladder"))
    }

    @Test
    fun `모드 값이 없으면_모두 제작 가능으로 본다`() {
        assertEquals(GameMode.ALL, GameMode.from(null))
    }
}
