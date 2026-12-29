package com.beok.runewords.detail.presentation.simulation

import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.option.OptionSectionTitle
import com.beok.runewords.common.option.OptionType
import com.beok.runewords.common.option.RuneWordOption
import com.beok.runewords.common.option.RuneWordOptionSection
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

internal class RuneWordsSimulationRuleTest {

    // 수수께끼처럼 같은 룬이 두 번 들어가지 않는 예와, 같은 룬이 두 번 들어가는 예를 함께 쓴다.
    private val enigma = listOf(Rune.JAH, Rune.ITH, Rune.BER)
    private val twinRunes = listOf(Rune.TAL, Rune.TAL, Rune.ETH)

    @Test
    fun `이미 넣은 룬은_다시 넣을 수 없다`() {
        assertFalse(canSocket(index = 0, socketed = listOf(0), runes = enigma))
        assertTrue(canSocket(index = 1, socketed = listOf(0), runes = enigma))
    }

    @Test
    fun `빈 홈이 없으면_룬을 넣을 수 없다`() {
        assertFalse(canSocket(index = 2, socketed = listOf(0, 1), runes = enigma.take(2)))
    }

    @Test
    fun `모든 홈을 채워야_완성이다`() {
        assertFalse(isComplete(socketed = listOf(0, 1), runes = enigma))
        assertTrue(isComplete(socketed = listOf(2, 1, 0), runes = enigma))
    }

    @Test
    fun `룬이 없는 룬워드는_완성되지 않는다`() {
        assertFalse(isComplete(socketed = emptyList(), runes = emptyList()))
        assertFalse(isRuneWord(socketed = emptyList(), runes = emptyList()))
    }

    @Test
    fun `순서대로 넣어야_룬워드가 된다`() {
        assertTrue(isRuneWord(socketed = listOf(0, 1, 2), runes = enigma))
        assertFalse(isRuneWord(socketed = listOf(1, 0, 2), runes = enigma))
    }

    @Test
    fun `같은 룬은_어느 쪽을 먼저 넣어도 룬워드가 된다`() {
        assertTrue(isRuneWord(socketed = listOf(1, 0, 2), runes = twinRunes))
    }

    @Test
    fun `홈 개수에 맞게_홈을 배치한다`() {
        assertEquals(listOf(listOf(0), listOf(1), listOf(2)), socketRows(3, isTwoHanded = false))
        assertEquals(listOf(listOf(0, 3), listOf(2, 1)), socketRows(4, isTwoHanded = false))
        assertEquals(listOf(listOf(1, 4), listOf(0), listOf(3, 2)), socketRows(5, isTwoHanded = false))
        assertEquals(listOf(listOf(0, 3), listOf(1, 4), listOf(2, 5)), socketRows(6, isTwoHanded = false))
    }

    @Test
    fun `양손 무기는_4소켓만 세로 한 줄로 바꾼다`() {
        assertEquals(
            expected = listOf(listOf(0), listOf(1), listOf(2), listOf(3)),
            actual = socketRows(4, isTwoHanded = true)
        )
        listOf(3, 5, 6).forEach {
            assertEquals(
                expected = socketRows(it, isTwoHanded = false),
                actual = socketRows(it, isTwoHanded = true)
            )
        }
    }

    @Test
    fun `구역이 여럿이면_고른 구역만 제목 없이 쓴다`() {
        val weaponOptions = listOf(RuneWordOption(type = OptionType.ENHANCED_DAMAGE))
        val armorOptions = listOf(RuneWordOption(type = OptionType.LIFE))
        val sections = listOf(
            RuneWordOptionSection(options = armorOptions, title = OptionSectionTitle.BODY_ARMOR),
            RuneWordOptionSection(options = weaponOptions, title = OptionSectionTitle.WEAPON)
        )

        assertEquals(
            expected = listOf(RuneWordOptionSection(options = weaponOptions, title = null)),
            actual = craftSections(sections, selectedIndex = 1)
        )
    }

    @Test
    fun `구역이 하나면_그 구역을 제목 없이 쓴다`() {
        val sections =
            listOf(RuneWordOptionSection(options = emptyList(), title = OptionSectionTitle.HELM))

        assertEquals(
            expected = listOf(RuneWordOptionSection(options = emptyList(), title = null)),
            actual = craftSections(sections, selectedIndex = 0)
        )
    }
}
