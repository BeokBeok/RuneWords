"""실행: python3 -m unittest discover -s .github/scripts"""

import unittest
from unittest.mock import patch

from release_smoke_report import find_problems, find_screens, format_report, parse_results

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
SCREENS = {"Home": "feature/home", "RuneInfo": "feature/info", "Ranking": "feature/ranking"}


class ReleaseSmokeReportTest(unittest.TestCase):
    def test_parse_keeps_multiline_reason_and_skips_unfinished_test(self):
        results = parse_results(OUTPUT)
        self.assertEqual(results["home"], (True, ""))
        self.assertFalse(results["runeInfo"][0])
        self.assertIn("FATAL EXCEPTION: main", results["runeInfo"][1])
        self.assertNotIn("ranking", results)

    def test_report_marks_changes_and_fails_without_result(self):
        report, passed = format_report(
            SCREENS, parse_results(OUTPUT), "1.0.0", ["feature/info/src/main/A.kt"], {"Home", "RuneInfo"}
        )
        self.assertFalse(passed)
        self.assertIn("| Home | - | ✅ 통과 |", report)
        self.assertIn("| RuneInfo | 변경됨 | ❌ 실패 |", report)
        self.assertIn("| Ranking | 새 화면 | ❌ 실패 |", report)
        self.assertNotIn("공통 코드", report)

    def test_all_passed(self):
        report, passed = format_report(
            {"Home": "feature/home"}, {"home": (True, "")}, "1.0.0", ["gradle/libs.versions.toml"], {"Home"}
        )
        self.assertTrue(passed)
        self.assertIn("공통 코드", report)

    def test_fails_when_no_screen_is_found(self):
        with patch("release_smoke_report.Path.glob", return_value=[]), self.assertRaises(SystemExit) as raised:
            find_screens()
        self.assertIn("::error::", raised.exception.code)

    def test_finds_missing_test_and_screen_function(self):
        problems = find_problems(
            {"Home": "feature/home", "Ranking": "feature/ranking"},
            "fun home() = assertOpens()",
            # 소문자로 시작하는 등록 함수는 화면 함수로 치지 않는다.
            {"feature/home": "fun HomeScreen(", "feature/ranking": "fun NavGraphBuilder.rankingScreen(\nfun RankingRoute("},
        )
        self.assertEqual(len(problems), 2)
        self.assertIn("ranking()", problems[0])
        self.assertIn("RankingScreen", problems[1])


if __name__ == "__main__":
    unittest.main()
