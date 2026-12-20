"""GA4 이벤트 `rune_option_filter_option`을 집계해 옵션 필터에서 많이 고르는 옵션을 출력한다.

읽기만 한다. GA4와 Remote Config를 바꾸지 않는다.
저장소와 Actions 로그가 공개이므로 이 스크립트는 로컬에서 실행한다.

읽는 법:
- 선택 수는 필터를 적용할 때마다 고른 칩마다 1씩 는다. 칩을 유지한 채 다시 적용하면 또 센다. 사용자 수를 함께 본다.
- 칩은 그 룬의 룬워드에 있는 옵션만 나온다. 많은 룬에 나오는 옵션일수록 전체 선택 수가 커지므로 룬별 결과를 함께 본다.

실행:
  pip install google-auth requests
  GA4_PROPERTY_ID=... GOOGLE_APPLICATION_CREDENTIALS=... python3 .github/scripts/report_option_filter.py

환경 변수:
- GA4_PROPERTY_ID: GA4 속성 ID (숫자)
- GOOGLE_APPLICATION_CREDENTIALS: GA4 속성을 읽을 수 있는 서비스 계정 키 파일 경로
- START_DATE (선택, 기본 2026-11-22. 옵션 필터를 배포한 날)
- END_DATE (선택, 기본 GA4 속성 시간대의 어제)
"""

import os
import sys
from collections import defaultdict
from datetime import datetime, timedelta
from zoneinfo import ZoneInfo

from update_ranking import NOT_SET_VALUES, property_time_zone, raise_for_status

EVENT_NAME = "rune_option_filter_option"
OPTION = "customEvent:option"
RUNE_NAME = "customEvent:runeName"
TOP_OPTIONS = 20
TOP_OPTIONS_PER_RUNE = 3


def missing_dimensions(session, property_id):
    """맞춤 측정기준이 등록되지 않으면 runReport가 400으로 실패한다. 원인을 바로 알리려고 먼저 확인한다."""
    response = session.get(f"https://analyticsdata.googleapis.com/v1beta/properties/{property_id}/metadata")
    raise_for_status(response)
    registered = {dimension["apiName"] for dimension in response.json().get("dimensions", [])}
    return [name for name in (OPTION, RUNE_NAME) if name not in registered]


def run_report(session, property_id, dimensions, start_date, end_date):
    """[(측정기준 값들, 선택 수, 사용자 수)]를 선택 수가 많은 순서로 돌려준다."""
    response = session.post(
        f"https://analyticsdata.googleapis.com/v1beta/properties/{property_id}:runReport",
        json={
            "dateRanges": [{"startDate": start_date, "endDate": end_date}],
            "dimensions": [{"name": name} for name in dimensions],
            "metrics": [{"name": "eventCount"}, {"name": "totalUsers"}],
            "dimensionFilter": {
                "filter": {"fieldName": "eventName", "stringFilter": {"value": EVENT_NAME}}
            },
            "orderBys": [{"metric": {"metricName": "eventCount"}, "desc": True}],
            "limit": 10000,
        },
    )
    raise_for_status(response)
    body = response.json()
    if body.get("metadata", {}).get("subjectToThresholding"):
        print("주의: GA4가 사용자 수가 적은 행을 숨겼습니다.", file=sys.stderr)
    return [
        (
            tuple(value["value"] for value in row.get("dimensionValues", [])),
            int(row["metricValues"][0]["value"]),
            int(row["metricValues"][1]["value"]),
        )
        for row in body.get("rows", [])
    ]


def format_report(total_rows, option_rows, rune_rows, pair_rows):
    """비중의 분모는 값이 있는 선택 수다. 측정기준 등록 전 데이터는 (not set)으로 나오므로 따로 적는다."""
    total, users = total_rows[0][1:] if total_rows else (0, 0)
    options = [row for row in option_rows if row[0][0] not in NOT_SET_VALUES]
    known = sum(count for _, count, _ in options)
    lines = [f"전체 선택 {total}회, 사용자 {users}명, option 값이 있는 선택 {known}회"]
    if not known:
        return "\n".join(lines)

    lines += ["", "| 순위 | 옵션 | 선택 | 비중 | 누적 비중 | 사용자 |", "|---|---|---|---|---|---|"]
    cumulative = 0
    for rank, ((option,), count, option_users) in enumerate(options[:TOP_OPTIONS], start=1):
        cumulative += count
        lines.append(
            f"| {rank} | {option} | {count} | {count / known:.1%} | {cumulative / known:.1%} | {option_users} |"
        )

    options_by_rune = defaultdict(list)
    for (option, rune), count, _ in pair_rows:
        if option not in NOT_SET_VALUES:
            options_by_rune[rune].append(f"{option} {count}")
    lines += ["", "| 룬 | 선택 | 사용자 | 많이 고른 옵션 |", "|---|---|---|---|"]
    for (rune,), count, rune_users in rune_rows:
        if rune not in NOT_SET_VALUES:
            top = ", ".join(options_by_rune[rune][:TOP_OPTIONS_PER_RUNE])
            lines.append(f"| {rune} | {count} | {rune_users} | {top} |")
    return "\n".join(lines)


def main():
    import google.auth
    from google.auth.transport.requests import AuthorizedSession

    property_id = os.environ["GA4_PROPERTY_ID"]
    credentials, _ = google.auth.default(scopes=["https://www.googleapis.com/auth/analytics.readonly"])
    session = AuthorizedSession(credentials)

    missing = missing_dimensions(session, property_id)
    if missing:
        sys.exit(
            f"맞춤 측정기준이 등록되지 않았습니다: {', '.join(missing)}\n"
            "GA4 관리 > 맞춤 정의에서 이벤트 범위로 등록하세요. 등록 전 데이터는 이 기준으로 나오지 않습니다."
        )

    time_zone = property_time_zone(session, property_id)
    yesterday = datetime.now(ZoneInfo(time_zone)).date() - timedelta(days=1)
    start_date = os.environ.get("START_DATE", "2026-11-22")
    end_date = os.environ.get("END_DATE", yesterday.isoformat())
    print(f"기간: {start_date} ~ {end_date} ({time_zone})")
    # 사용자 수는 행끼리 더할 수 없어서 기준마다 따로 조회한다.
    reports = [
        run_report(session, property_id, dimensions, start_date, end_date)
        for dimensions in ([], [OPTION], [RUNE_NAME], [OPTION, RUNE_NAME])
    ]
    print(format_report(*reports))


if __name__ == "__main__":
    main()
