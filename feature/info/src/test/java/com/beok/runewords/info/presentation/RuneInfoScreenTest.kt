package com.beok.runewords.info.presentation

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.common.model.Rune
import com.beok.runewords.common.resource.armorResourceID
import com.beok.runewords.common.resource.helmResourceID
import com.beok.runewords.common.resource.shieldResourceID
import com.beok.runewords.common.resource.weaponResourceID
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class RuneInfoScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `룬을 소켓에 넣었을 때의 효과를_무기 투구 갑옷 방패 모두 표시한다`() {
        composeRule.setContent { RuneInfoScreen(rune = Rune.EL) }

        // 투구와 갑옷처럼 문구가 같은 효과가 있으므로 문구마다 표시된 개수를 비교한다.
        effects(Rune.EL).groupingBy { it }.eachCount().forEach { (text, count) ->
            assertEquals(text, count, composeRule.onAllNodesWithText(text).fetchSemanticsNodes().size)
        }
    }

    @Test
    fun `알 수 없는 룬이면_아무것도 그리지 않는다`() {
        composeRule.setContent { RuneInfoScreen(rune = null) }

        assertEquals(0, composeRule.onRoot().fetchSemanticsNode().children.size)
    }

    private fun effects(rune: Rune): List<String> =
        listOf(rune.weaponResourceID, rune.helmResourceID, rune.armorResourceID, rune.shieldResourceID)
            .map(context::getString)
}
