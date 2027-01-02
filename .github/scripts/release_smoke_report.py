#!/usr/bin/env python3
"""릴리즈 화면 진입 테스트 결과를 직전 버전과의 변경 사항과 함께 마크다운 표로 출력한다.

화면 목록은 feature 모듈의 `composable<경로>` 선언에서 읽는다. 경로 RuneInfo의 테스트 이름은 runeInfo다.
테스트가 없거나 통과하지 못한 화면이 있으면 1로 끝난다.

사용법:
- release_smoke_report.py <instrumentation.txt>: 결과 표를 출력한다.
- release_smoke_report.py --check: 모든 화면에 테스트와 `경로Screen` 함수가 있는지만 검사한다.
"""
import re
import subprocess
import sys
from pathlib import Path

TEST_FILE = Path("benchmark/src/main/java/com/beok/benchmark/ReleaseSmokeTest.kt")
ROUTE = re.compile(r"\bcomposable<(\w+)>")
# 어느 화면에나 영향을 줄 수 있는 파일이다.
SHARED = re.compile(r"^(app|common|tracking|build-logic|gradle)/|^[^/]+\.gradle\.kts$|^gradle\.properties$")
NOT_SHIPPED = re.compile(r"/src/(test|androidTest)/")


def git(*args):
    return subprocess.run(["git", *args], check=True, capture_output=True, text=True).stdout


def find_screens():
    """{화면 이름: 모듈 경로}"""
    screens = {}
    for path in sorted(Path("feature").glob("*/src/main/**/*.kt")):
        for name in ROUTE.findall(path.read_text()):
            screens[name] = "/".join(path.parts[:2])
    # 화면 등록 방식이 바뀌면 0개를 찾는다. 이때 "누락 없음"으로 통과하지 않게 한다.
    if not screens:
        sys.exit("::error::composable<경로> 선언을 찾지 못했습니다. 화면 등록 방식이 바뀌었으면 ROUTE를 수정하세요.")
    return screens


def test_name(screen):
    return screen[0].lower() + screen[1:]


def parse_results(text):
    """`am instrument -r` 출력에서 {테스트 이름: (통과 여부, 실패 이유)}를 읽는다."""
    results = {}
    status = {}
    key = None
    for line in text.splitlines():
        if line.startswith("INSTRUMENTATION_STATUS: "):
            key, _, value = line.removeprefix("INSTRUMENTATION_STATUS: ").partition("=")
            status[key] = value
        elif line.startswith("INSTRUMENTATION_STATUS_CODE: "):
            code = int(line.removeprefix("INSTRUMENTATION_STATUS_CODE: "))
            # 1은 테스트 시작이다.
            if code != 1 and "test" in status:
                results[status["test"]] = (code == 0, status.get("stack", ""))
            status, key = {}, None
        elif key:
            status[key] += "\n" + line
    return results


def describe_change(screen, module, changed_files, previous_screens):
    if screen not in previous_screens:
        return "새 화면"
    if any(path.startswith(f"{module}/") for path in changed_files):
        return "변경됨"
    return "-"


def format_report(screens, results, base, changed_files, previous_screens):
    """(마크다운, 모두 통과했는지)"""
    lines = [f"## 릴리즈 화면 진입 테스트 (`{base}` 이후)", "", "| 화면 | 변경 | 결과 |", "|---|---|---|"]
    failures = []
    for screen, module in screens.items():
        passed, reason = results.get(test_name(screen), (False, "테스트 결과가 없습니다."))
        change = describe_change(screen, module, changed_files, previous_screens)
        lines.append(f"| {screen} | {change} | {'✅ 통과' if passed else '❌ 실패'} |")
        if not passed:
            failures += ["", f"### {screen}", "```", *reason.splitlines()[:30], "```"]
    if any(SHARED.search(path) for path in changed_files):
        lines += ["", "공통 코드나 빌드 설정도 바뀌었습니다. 모든 화면이 영향을 받을 수 있습니다."]
    return "\n".join(lines + failures), not failures


def find_problems(screens, test_source, sources):
    """테스트나 `경로Screen` 함수가 없는 화면의 오류 문구. sources는 {모듈 경로: 소스 전체}다."""
    problems = []
    for screen, module in screens.items():
        if not re.search(rf"\bfun {test_name(screen)}\(\)", test_source):
            problems.append(f"{screen} 화면의 진입 테스트가 없습니다. {TEST_FILE}에 {test_name(screen)}()을 추가하세요.")
        if not re.search(rf"\bfun {screen}Screen\(", sources[module]):
            problems.append(f"{screen} 화면의 @Composable 함수가 없습니다. {module}에서 이름을 {screen}Screen으로 지으세요.")
    return problems


def check():
    screens = find_screens()
    sources = {
        module: "\n".join(path.read_text() for path in Path(module).glob("src/main/**/*.kt"))
        for module in screens.values()
    }
    problems = find_problems(screens, TEST_FILE.read_text(), sources)
    for problem in problems:
        print(f"::error::{problem}")
    if not problems:
        print("모든 화면에 진입 테스트와 Screen 함수가 있습니다.")
    return 1 if problems else 0


def main():
    if sys.argv[1] == "--check":
        return check()
    base = git("describe", "--tags", "--abbrev=0", "--match", "[0-9]*.[0-9]*.[0-9]*", "HEAD^").strip()
    changed = [p for p in git("diff", "--name-only", base, "HEAD").splitlines() if not NOT_SHIPPED.search(p)]
    # 직전 버전에 화면이 하나도 없으면 git grep이 1로 끝나지만, 첫 화면(Home)은 늘 있다.
    previous = set(ROUTE.findall(git("grep", "-h", "composable<", base, "--", "feature/*/src/main/*")))
    report, passed = format_report(
        find_screens(), parse_results(Path(sys.argv[1]).read_text()), base, changed, previous
    )
    print(report)
    return 0 if passed else 1


if __name__ == "__main__":
    sys.exit(main())
