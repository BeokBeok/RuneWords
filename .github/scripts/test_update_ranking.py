"""실행: python3 -m unittest discover -s .github/scripts"""

import unittest
from datetime import datetime

from update_ranking import date_range


def week(y, m, d):
    return date_range("Asia/Seoul", now=datetime(y, m, d, 3))


class DateRangeTest(unittest.TestCase):
    def test_monday_uses_week_ending_yesterday(self):
        self.assertEqual(week(2026, 12, 14), ("2026-12-07", "2026-12-13"))

    def test_sunday_uses_previous_week(self):
        self.assertEqual(week(2026, 12, 13), ("2026-11-30", "2026-12-06"))

    def test_wednesday(self):
        self.assertEqual(week(2026, 12, 16), ("2026-12-07", "2026-12-13"))

    def test_week_crossing_new_year(self):
        self.assertEqual(week(2027, 1, 4), ("2026-12-28", "2027-01-03"))


if __name__ == "__main__":
    unittest.main()
