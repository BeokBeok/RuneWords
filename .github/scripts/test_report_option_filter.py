"""실행: python3 -m unittest discover -s .github/scripts"""

import unittest
from unittest.mock import Mock

from report_option_filter import OPTION, RUNE_NAME, format_report, missing_dimensions, run_report


class ReportOptionFilterTest(unittest.TestCase):
    def test_missing_dimensions(self):
        session = Mock()
        session.get.return_value.json.return_value = {"dimensions": [{"apiName": RUNE_NAME}]}
        self.assertEqual(missing_dimensions(session, "1"), [OPTION])

    def test_run_report_parses_rows(self):
        session = Mock()
        session.post.return_value.json.return_value = {
            "rows": [
                {
                    "dimensionValues": [{"value": "STRENGTH"}, {"value": "Ber"}],
                    "metricValues": [{"value": "3"}, {"value": "2"}],
                }
            ]
        }
        rows = run_report(session, "1", [OPTION, RUNE_NAME], "2026-11-22", "2026-12-19")
        self.assertEqual(rows, [(("STRENGTH", "Ber"), 3, 2)])

    def test_share_excludes_not_set(self):
        report = format_report(
            total_rows=[((), 14, 5)],
            option_rows=[(("(not set)",), 10, 4), (("STRENGTH",), 3, 2), (("LIFE",), 1, 1)],
            rune_rows=[(("Ber",), 14, 5)],
            pair_rows=[(("(not set)", "Ber"), 10, 4), (("STRENGTH", "Ber"), 3, 2), (("LIFE", "Ber"), 1, 1)],
        )
        self.assertIn("전체 선택 14회, 사용자 5명, option 값이 있는 선택 4회", report)
        self.assertIn("| 1 | STRENGTH | 3 | 75.0% | 75.0% | 2 |", report)
        self.assertIn("| 2 | LIFE | 1 | 25.0% | 100.0% | 1 |", report)
        self.assertIn("| Ber | 14 | 5 | STRENGTH 3, LIFE 1 |", report)

    def test_no_data(self):
        self.assertEqual(format_report([], [], [], []), "전체 선택 0회, 사용자 0명, option 값이 있는 선택 0회")


if __name__ == "__main__":
    unittest.main()
