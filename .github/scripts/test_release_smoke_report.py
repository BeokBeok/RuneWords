"""실행: python3 -m unittest discover -s .github/scripts"""

import unittest
from unittest.mock import patch

from release_smoke_report import SCREEN, find_screens, format_report, parse_results

OUTPUT = """INSTRUMENTATION_STATUS: class=com.beok.benchmark.ReleaseSmokeTest
INSTRUMENTATION_STATUS: test=home
INSTRUMENTATION_STATUS_CODE: 1
INSTRUMENTATION_STATUS: test=home
INSTRUMENTATION_STATUS_CODE: 0
INSTRUMENTATION_STATUS: test=runeInfo
INSTRUMENTATION_STATUS_CODE: 1
INSTRUMENTATION_STATUS: stack=java.lang.AssertionError: 앱이 크래시했습니다.
FATAL EXCEPTION: main
INSTRUMENTATION_STATUS: test=runeInfo
INSTRUMENTATION_STATUS_CODE: -2
INSTRUMENTATION_STATUS: test=ranking
INSTRUMENTATION_STATUS_CODE: 1
"""
SCREENS = {
    "Home": "feature/home/src/main/HomeScreen.kt",
    "RuneInfo": "feature/info/src/main/RuneInfoScreen.kt",
    "Ranking": "feature/ranking/src/main/RankingScreen.kt",
}


class ReleaseSmokeReportTest(unittest.TestCase):
    def test_parse_keeps_multiline_reason_and_skips_unfinished_test(self):
        results = parse_results(OUTPUT)
        self.assertEqual(results["home"], (True, ""))
        self.assertFalse(results["runeInfo"][0])
        self.assertIn("FATAL EXCEPTION: main", results["runeInfo"][1])
        self.assertNotIn("ranking", results)

    def test_report_marks_changes_and_fails_without_result(self):
        report, passed = format_report(
            SCREENS,
            parse_results(OUTPUT),
            "1.0.0",
            ["feature/info/src/main/A.kt", SCREENS["Ranking"]],
            [SCREENS["Ranking"]],
        )
        self.assertFalse(passed)
        self.assertIn("| Home | - | ✅ 통과 |", report)
        self.assertIn("| RuneInfo | 변경됨 | ❌ 실패 |", report)
        self.assertIn("| Ranking | 새 화면 | ❌ 실패 |", report)
        self.assertNotIn("공통 코드", report)

    def test_all_passed(self):
        report, passed = format_report(
            {"Home": SCREENS["Home"]}, {"home": (True, "")}, "1.0.0", ["gradle/libs.versions.toml"], []
        )
        self.assertTrue(passed)
        self.assertIn("공통 코드", report)

    def test_report_fails_when_test_has_no_screen(self):
        report, passed = format_report(
            {"Home": SCREENS["Home"]}, {"home": (True, ""), "ranking": (True, "")}, "1.0.0", [], []
        )
        self.assertFalse(passed)
        self.assertIn("| ranking() | 화면 없음 | ❌ 실패 |", report)
        self.assertIn("RankingScreen", report)

    def test_fails_when_no_screen_is_found(self):
        with patch("release_smoke_report.Path.glob", return_value=[]), self.assertRaises(SystemExit) as raised:
            find_screens()
        self.assertIn("::error::", raised.exception.code)

    def test_finds_only_composable_functions_ending_with_screen(self):
        source = """
@Composable
internal fun HomeScreen(
@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Suppress("LongMethod")
fun RankingScreen(
@Composable
internal fun NotificationRoute(
@Composable
private fun TrackScreenView(
fun NavGraphBuilder.detailScreen(
"""
        self.assertEqual(SCREEN.findall(source), ["Home", "Ranking"])


if __name__ == "__main__":
    unittest.main()
