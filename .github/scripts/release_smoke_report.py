#!/usr/bin/env python3
"""릴리즈 화면 진입 테스트 결과를 직전 버전과의 변경 사항과 함께 마크다운 표로 출력한다.

이름이 Screen으로 끝나는 @Composable 함수를 화면으로 본다. RuneInfoScreen의 테스트 이름은 runeInfo다.
테스트가 없거나 통과하지 못한 화면이 있으면 1로 끝난다.

사용법:
- release_smoke_report.py <instrumentation.txt>: 결과 표를 출력한다.
- release_smoke_report.py --check: 화면과 테스트가 서로 빠짐없이 짝이 맞는지만 검사한다.
"""
import re
import subprocess
import sys
from pathlib import Path

TEST_FILE = Path("benchmark/src/main/java/com/beok/benchmark/ReleaseSmokeTest.kt")
# @Composable과 fun 사이에는 다른 애너테이션과 제한자(internal 등)가 올 수 있다.
SCREEN = re.compile(r"@Composable\b\s*(?:@\w+(?:\([^)]*\))?\s*)*(?:\w+\s+)*?fun\s+(\w+)Screen\(")
TEST = re.compile(r"@Test\s+fun (\w+)\(\)")
# 최소 버전보다 낮은 앱에서만 열린다. 배포할 최신 버전에서는 열 수 없어 테스트하지 않는다.
NOT_TESTABLE = {"UpdateRequired"}
# 어느 화면에나 영향을 줄 수 있는 파일이다.
SHARED = re.compile(r"^(app|common|tracking|build-logic|gradle)/|^[^/]+\.gradle\.kts$|^gradle\.properties$")
NOT_SHIPPED = re.compile(r"/src/(test|androidTest)/")


def git(*args):
    return subprocess.run(["git", *args], check=True, capture_output=True, text=True).stdout


def find_screens():
    """{화면 이름: 파일 경로}"""
    screens = {}
    for module in ("app", "feature/*"):
        for path in sorted(Path().glob(f"{module}/src/main/**/*.kt")):
            for name in SCREEN.findall(path.read_text()):
                if name not in NOT_TESTABLE:
                    screens[name] = path.as_posix()
    # 이름 규칙이 바뀌면 0개를 찾는다. 이때 "누락 없음"으로 통과하지 않게 한다.
    if not screens:
        sys.exit("::error::이름이 Screen으로 끝나는 @Composable 함수를 찾지 못했습니다.")
    return screens


def test_name(screen):
    return screen[0].lower() + screen[1:]


def find_orphan_tests(screens, tests):
    """화면을 지웠거나 화면 이름에서 Screen이 빠져 짝이 없는 테스트 이름"""
    return sorted(set(tests) - {test_name(screen) for screen in screens})


def orphan_message(name):
    screen = name[0].upper() + name[1:] + "Screen"
    return (
        f"{name}() 테스트에 맞는 {screen}이 없습니다. 화면을 지웠으면 {TEST_FILE}에서 {name}()도 지우세요. "
        f"화면이 남아 있으면 함수 이름을 {screen}으로 지으세요."
    )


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


def describe_change(path, changed_files, added_files):
    if path in added_files:
        return "새 화면"
    module = path.split("/src/")[0]
    if any(changed.startswith(f"{module}/") for changed in changed_files):
        return "변경됨"
    return "-"


def format_report(screens, results, base, changed_files, added_files):
    """(마크다운, 모두 통과했는지)"""
    lines = [f"## 릴리즈 화면 진입 테스트 (`{base}` 이후)", "", "| 화면 | 변경 | 결과 |", "|---|---|---|"]
    failures = []
    for screen, path in screens.items():
        passed, reason = results.get(test_name(screen), (False, "테스트 결과가 없습니다."))
        change = describe_change(path, changed_files, added_files)
        lines.append(f"| {screen} | {change} | {'✅ 통과' if passed else '❌ 실패'} |")
        if not passed:
            failures += ["", f"### {screen}", "```", *reason.splitlines()[:30], "```"]
    for name in find_orphan_tests(screens, results):
        lines.append(f"| {name}() | 화면 없음 | ❌ 실패 |")
        failures += ["", orphan_message(name)]
    if any(SHARED.search(path) for path in changed_files):
        lines += ["", "공통 코드나 빌드 설정도 바뀌었습니다. 모든 화면이 영향을 받을 수 있습니다."]
    return "\n".join(lines + failures), not failures


def check():
    screens = find_screens()
    tests = TEST.findall(TEST_FILE.read_text())
    problems = [
        f"{s}Screen의 진입 테스트가 없습니다. {TEST_FILE}에 {test_name(s)}()을 추가하세요."
        for s in screens
        if test_name(s) not in tests
    ] + [orphan_message(name) for name in find_orphan_tests(screens, tests)]
    for problem in problems:
        print(f"::error::{problem}")
    if not problems:
        print("모든 화면과 진입 테스트의 짝이 맞습니다.")
    return 1 if problems else 0


def main():
    if sys.argv[1] == "--check":
        return check()
    base = git("describe", "--tags", "--abbrev=0", "--match", "[0-9]*.[0-9]*.[0-9]*", "HEAD^").strip()
    changed = [p for p in git("diff", "--name-only", base, "HEAD").splitlines() if not NOT_SHIPPED.search(p)]
    added = git("diff", "--name-only", "--diff-filter=A", base, "HEAD").splitlines()
    report, passed = format_report(
        find_screens(), parse_results(Path(sys.argv[1]).read_text()), base, changed, added
    )
    print(report)
    return 0 if passed else 1


if __name__ == "__main__":
    sys.exit(main())
