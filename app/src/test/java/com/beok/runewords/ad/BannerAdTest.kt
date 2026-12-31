package com.beok.runewords.ad

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import com.beok.runewords.common.resource.R as ResourceR

@RunWith(RobolectricTestRunner::class)
internal class BannerAdTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val canRequestAds = MutableStateFlow(false)

    @Before
    fun setUp() {
        composeRule.setContent {
            Box(modifier = Modifier.testTag(TAG)) {
                BannerAd(canRequestAds, ResourceR.string.admob_banner_app_key)
            }
        }
    }

    @Test
    fun `광고 동의가 없으면_자리를 차지하지 않고_동의하면 광고를 불러오기 전에 높이를 잡는다`() {
        assertEquals(0.dp, bannerHeight())

        canRequestAds.value = true

        assertTrue(bannerHeight() >= MinBannerHeight)
    }

    private fun bannerHeight() = composeRule.onNodeWithTag(TAG).getBoundsInRoot().height

    private companion object {
        private const val TAG = "banner"
        private val MinBannerHeight = 50.dp
    }
}
