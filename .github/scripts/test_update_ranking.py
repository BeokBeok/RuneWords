"""실행: python3 -m unittest discover -s .github/scripts"""

import json
import unittest
from datetime import datetime
from unittest.mock import MagicMock

from update_ranking import build_ranking, date_range, previous_week, publish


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


class PreviousWeekTest(unittest.TestCase):
    def test_monday_to_sunday_before_start(self):
        self.assertEqual(previous_week("2026-12-07"), ("2026-11-30", "2026-12-06"))

    def test_crossing_new_year(self):
        self.assertEqual(previous_week("2027-01-04"), ("2026-12-28", "2027-01-03"))


class BuildRankingTest(unittest.TestCase):
    def build(self, previous_rune_rows):
        return build_ranking(
            rune_rows=[("Ber", 5), ("jah", 3), ("ber", 1), ("(not set)", 99)],
            rune_words_rows=[("enigma", 2)],
            previous_rune_rows=previous_rune_rows,
            previous_rune_words_rows=[("spirit", 4), ("enigma", 4)],
            period_days=7,
            size=2,
            start_date="2026-12-07",
            end_date="2026-12-13",
        )

    def test_adds_whole_previous_week_and_keeps_existing_fields(self):
        self.assertEqual(
            self.build([("JAH", 9), ("ist", 7), ("ber", 1)]),
            {
                "periodDays": 7,
                "startDate": "2026-12-07",
                "endDate": "2026-12-13",
                "runes": ["ber", "jah"],
                "runeWords": ["enigma"],
                "previousRunes": ["jah", "ist", "ber"],
                "previousRuneWords": ["enigma", "spirit"],
            },
        )

    def test_no_previous_data_is_empty_list(self):
        self.assertEqual(self.build([])["previousRunes"], [])


class PublishTest(unittest.TestCase):
    def test_changes_only_ranking_parameter(self):
        force_update = {"defaultValue": {"value": "3.10.0"}}
        session = MagicMock()
        session.get.return_value.headers = {"ETag": "etag"}
        session.get.return_value.json.return_value = {
            "parameters": {"key_force_update_version": force_update, "key_ranking": {"defaultValue": {"value": "{}"}}},
        }

        publish(session, "project", {"runes": ["ber"], "previousRunes": ["jah"]})

        kwargs = session.put.call_args.kwargs
        parameters = json.loads(kwargs["data"])["parameters"]
        self.assertEqual(kwargs["headers"]["If-Match"], "etag")
        self.assertEqual(parameters["key_force_update_version"], force_update)
        self.assertEqual(
            json.loads(parameters["key_ranking"]["defaultValue"]["value"]),
            {"runes": ["ber"], "previousRunes": ["jah"]},
        )


if __name__ == "__main__":
    unittest.main()
