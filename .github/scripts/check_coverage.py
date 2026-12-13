#!/usr/bin/env python3
"""모듈마다 JaCoCo 명령어 커버리지가 기준 이상인지 검사한다.

전체 합계는 옵션 카탈로그 데이터가 대부분이라 기준으로 쓰지 않는다.
사용법: check_coverage.py <최소 퍼센트>
"""
import glob
import sys
import xml.etree.ElementTree as ET

REPORT_GLOB = "**/build/reports/jacoco/**/jacocoTestDebugUnitTestReport.xml"


def instruction_coverage(path):
    """리포트의 (covered, missed). 클래스가 없는 리포트는 None이다."""
    for counter in ET.parse(path).getroot().findall("counter"):
        if counter.get("type") == "INSTRUCTION":
            return int(counter.get("covered")), int(counter.get("missed"))
    return None


def main():
    minimum = float(sys.argv[1])
    reports = sorted(glob.glob(REPORT_GLOB, recursive=True))
    if not reports:
        print("::error::JaCoCo 리포트가 없습니다.")
        return 1
    failed = False
    for path in reports:
        module = path.split("/build/")[0]
        counts = instruction_coverage(path)
        if counts is None:
            continue
        covered, missed = counts
        percent = covered / (covered + missed) * 100
        print(f"{module}: {percent:.1f}%")
        if percent < minimum:
            print(f"::error::{module} 커버리지 {percent:.1f}%가 기준 {minimum:.0f}%보다 낮습니다.")
            failed = True
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
