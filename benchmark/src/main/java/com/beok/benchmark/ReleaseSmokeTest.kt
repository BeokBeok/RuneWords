package com.beok.benchmark

import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestName
import org.junit.runner.RunWith

/**
 * 릴리즈 앱에서 화면마다 진입이 되는지 확인한다. 기기 언어는 영어여야 한다.
 *
 * 테스트 이름은 화면 함수 이름에서 Screen을 빼고 첫 글자를 소문자로 바꾼 것이다(RuneInfoScreen → runeInfo).
 * `release_smoke_report.py`가 이 이름으로 테스트를 찾는다.
 * 홈에서 룬을 누르면 랭킹 집계용 이벤트(rune_click)가 나가므로 조합과 상세 화면은 App Links로 연다.
 *
 * .github/scripts/release_smoke_test.sh로 실행한다.
 */
@RunWith(AndroidJUnit4::class)
class ReleaseSmokeTest {

    @get:Rule
    val testName = TestName()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(instrumentation)

    @Before
    fun skipOnBenchmarkRun() {
        // Baseline Profile 생성과 벤치마크는 이 모듈의 테스트를 모두 실행하면서 이 인자를 넘긴다.
        val enabledRules = InstrumentationRegistry.getArguments()
            .getString("androidx.benchmark.enabledRules")
        assumeTrue(enabledRules == null)
    }

    @Test
    fun home() = assertOpens(expected = By.text("Diablo2 RuneWords"))

    @Test
    fun notification() = assertOpens(
        By.desc("Notification settings"),
        expected = By.text("Ladder season")
    )

    @Test
    fun ranking() = assertOpens(
        By.desc("Ranking"),
        expected = By.text("Most searched runes")
    )

    @Test
    fun combination() = assertOpens(
        path = "rune/AMN",
        expected = By.text("Edge")
    )

    @Test
    fun runeInfo() = assertOpens(
        By.desc("Rune info"),
        path = "rune/AMN",
        expected = By.text("Transmute")
    )

    @Test
    fun detail() = assertOpens(
        path = "runewords/call_to_arms",
        expected = By.text("Call to Arms")
    )

    /** 앱을 [path]로 새로 열고 [clicks]를 차례로 누르면 [expected]가 보여야 한다. */
    private fun assertOpens(vararg clicks: BySelector, path: String = "", expected: BySelector) {
        device.executeShellCommand("logcat -b crash -c")
        // 네트워크 오류로 한 번 실패할 수 있어 두 번까지 연다. 크래시는 다시 열지 않고 실패로 처리한다.
        val isOpened = (1..MAX_ATTEMPTS).any {
            crashLog().isEmpty() && open(path, clicks.toList(), expected)
        }
        // 화면이 뜬 직후의 크래시(예: 배너 광고)도 잡는다.
        Thread.sleep(SETTLE_MS)
        takeScreenshot()
        val crash = crashLog()
        if (crash.isNotEmpty()) fail("앱이 크래시했습니다.\n$crash")
        assertTrue("화면에서 $expected 을(를) 찾지 못했습니다.", isOpened && find(expected) != null)
    }

    private fun open(path: String, clicks: List<BySelector>, expected: BySelector): Boolean {
        device.executeShellCommand("am force-stop $TARGET_PACKAGE_NAME")
        val intent = if (path.isEmpty()) {
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        } else {
            Intent(Intent.ACTION_VIEW, Uri.parse("https://d2-runewords.web.app/$path"))
        }
        instrumentation.context.startActivity(
            intent
                .setClassName(TARGET_PACKAGE_NAME, "$TARGET_PACKAGE_NAME.RuneWordsActivity")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        clicks.forEach {
            val target = find(it) ?: return false
            target.click()
        }
        return find(expected) != null
    }

    /** 처음 실행할 때 뜨는 툴팁은 모달 팝업이라 뒤의 화면을 찾지 못하게 한다. 뒤로 가기로 닫으면서 찾는다. */
    private fun find(selector: BySelector): UiObject2? {
        val deadline = SystemClock.uptimeMillis() + TIMEOUT_MS
        while (SystemClock.uptimeMillis() < deadline) {
            if (instrumentation.uiAutomation.windows.any { it.title == "Pop-Up Window" }) {
                device.pressBack()
            }
            device.waitForIdle()
            device.findObject(selector)?.let { return it }
            Thread.sleep(POLL_MS)
        }
        return null
    }

    private fun crashLog(): String = device.executeShellCommand("logcat -b crash -d -v raw")
        .takeIf { TARGET_PACKAGE_NAME in it }
        .orEmpty()

    private fun takeScreenshot() {
        val directory = instrumentation.context.externalMediaDirs.first()
        device.takeScreenshot(File(directory, "${testName.methodName}.png"))
    }

    private companion object {
        const val TIMEOUT_MS = 20_000L
        const val POLL_MS = 500L
        const val SETTLE_MS = 3_000L
        const val MAX_ATTEMPTS = 2
    }
}
