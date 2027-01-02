package com.beok.benchmark

import android.os.SystemClock
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Baseline Profile을 수집한다. 기기 언어는 영어여야 한다.
 *
 * ./gradlew :app:generateBaselineProfile
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun generate() = baselineProfileRule.collect(
        packageName = TARGET_PACKAGE_NAME,
        includeInStartupProfile = true
    ) {
        startActivityAndWait()
        openCombination()
        openDetail()
    }

    private fun MacrobenchmarkScope.openCombination() {
        find(By.text(RUNE), tooltip = HOME_TOOLTIP).click()
        find(By.text(RUNE_WORDS), tooltip = COMBINATION_TOOLTIP)
    }

    private fun MacrobenchmarkScope.openDetail() {
        find(By.text(RUNE_WORDS)).click()
        find(By.desc(DETAIL_ACTION))
    }

    /** 첫 실행 툴팁이 떠 있으면 뒤 화면을 읽을 수 없어 먼저 닫는다. 요소가 없으면 실패한다. */
    private fun MacrobenchmarkScope.find(selector: BySelector, tooltip: String? = null): UiObject2 {
        val deadline = SystemClock.uptimeMillis() + TIMEOUT_MS
        while (SystemClock.uptimeMillis() < deadline) {
            device.waitForIdle()
            if (tooltip != null && device.hasObject(By.text(tooltip))) {
                device.click(1, device.displayHeight / 2)
                continue
            }
            device.wait(Until.findObject(selector), POLL_MS)?.let { return it }
        }
        error("찾지 못했습니다: $selector")
    }

    private companion object {
        const val RUNE = "Amn"
        const val RUNE_WORDS = "Spirit"
        const val HOME_TOOLTIP = "Ranking"
        const val COMBINATION_TOOLTIP = "Option filter"

        // 상세 내용을 불러온 뒤에만 나오는 상단 바 버튼이다.
        const val DETAIL_ACTION = "Crafting simulation"
        const val TIMEOUT_MS = 20_000L
        const val POLL_MS = 500L
    }
}
