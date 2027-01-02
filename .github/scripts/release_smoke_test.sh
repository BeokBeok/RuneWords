#!/usr/bin/env bash
# 연결된 에뮬레이터에 릴리즈 AAB를 설치하고 화면 진입 테스트를 실행한다.
# 사용법: release_smoke_test.sh <AAB> <bundletool.jar> <결과 디렉터리>
# 먼저 ./gradlew :benchmark:assembleBenchmarkRelease 로 테스트 APK를 만들어야 한다.
# 테스트 결과 판정은 release_smoke_report.py가 한다.
set -euo pipefail

aab=$1
bundletool=$2
out=$3
app=com.beok.runewords
test_app=com.beok.benchmark
debug_keystore="$HOME/.android/debug.keystore"

mkdir -p "$out"

# 배포용 서명 키를 쓰지 않도록 디버그 키로 서명한다. 디버그 키는 테스트 APK를 빌드할 때 생긴다.
java -jar "$bundletool" build-apks --overwrite --bundle="$aab" --output="$out/app.apks" \
  --ks="$debug_keystore" --ks-pass=pass:android --ks-key-alias=androiddebugkey --key-pass=pass:android
java -jar "$bundletool" install-apks --apks="$out/app.apks" --adb="$(command -v adb)"
rm "$out/app.apks"
adb install -r benchmark/build/outputs/apk/benchmarkRelease/benchmark-benchmarkRelease.apk

# 디버그 모드로 보낸 이벤트는 GA4 보고서와 랭킹 집계에서 빠진다.
adb shell setprop debug.firebase.analytics.app "$app"

adb logcat -c
# am instrument는 테스트가 실패해도 0으로 끝난다.
adb shell am instrument -w -r -e class "$test_app.ReleaseSmokeTest" \
  "$test_app/androidx.test.runner.AndroidJUnitRunner" | tee "$out/instrumentation.txt"
adb logcat -d > "$out/logcat.txt"
# 스크린샷이 없어도 결과 표는 만들 수 있게 한다.
adb pull "/sdcard/Android/media/$test_app/." "$out/screenshots" || true
