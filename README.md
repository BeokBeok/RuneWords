# Runewords
[![Play Store](https://github.com/BeokBeok/RuneWords/actions/workflows/play_store.yml/badge.svg)](https://github.com/BeokBeok/RuneWords/actions/workflows/play_store.yml)

Diablo 2 룬과 룬워드 정보를 보여주는 Android 앱입니다.

[Google Play에서 받기](https://play.google.com/store/apps/details?id=com.beok.runewords)

## 기능
- **룬 목록**: 홈 화면에서 모든 룬을 보여줍니다.
- **룬 정보**: 룬을 무기, 방어구, 투구, 방패에 넣었을 때의 효과를 보여줍니다.
- **룬워드 조합**: 룬을 선택하면 그 룬이 들어가는 룬워드를 레벨 순으로 보여줍니다. 필요한 룬, 소켓 수, 장착 가능 아이템도 표시합니다.
- **룬워드 상세**: 룬워드의 필요 룬, 장착 가능 아이템, 옵션을 보여줍니다. 스탠다드/래더 제작 가능 여부도 표시합니다.
- **랭킹**: 최근 기간 동안 많이 조회된 룬과 룬워드를 보여줍니다.
- **래더 시즌 알림**: 래더 시즌이 시작되기 전날과 당일에 푸시 알림을 보냅니다. 알림 설정 화면에서 켭니다.
- **App Links**: 링크로 룬워드 조합 화면과 룬워드 상세 화면을 바로 엽니다.

## 모듈 구조
```mermaid
graph TD
    app[":app"] --> home[":feature:home"]
    app --> info[":feature:info"]
    app --> combination[":feature:combination"]
    app --> detail[":feature:detail"]
    app --> ranking[":feature:ranking"]
    app --> notification[":feature:notification"]
    app -. baselineProfile .-> benchmark[":benchmark"]
    home & info & combination & detail & ranking & notification --> resource[":common:resource"]
    home & info & combination & detail & ranking & notification --> model[":common:model"]
    home & info & combination & detail & ranking & notification --> tracking[":tracking"]
    combination & detail --> option[":common:option"]
    resource --> model
    app --> resource
    app --> tracking
    app & combination & detail & ranking & notification -. test .-> fixture[":test:fixture"]
```

| 모듈 | 역할 |
|------|------|
| `:app` | 진입점, Navigation, 광고, 인앱 업데이트/리뷰, App Check |
| `:feature:home` | 룬 목록 화면 |
| `:feature:info` | 룬 정보 화면 |
| `:feature:combination` | 룬별 룬워드 목록 화면 |
| `:feature:detail` | 룬워드 상세 화면 |
| `:feature:ranking` | 룬/룬워드 랭킹 화면 |
| `:feature:notification` | 래더 시즌 푸시 알림, 알림 설정 화면, 홈 제안 카드 |
| `:common:model` | 룬 모델, Result 등 공통 모델 (순수 Kotlin) |
| `:common:resource` | 룬 이름·아이콘·옵션 리소스 연결, drawable, strings, themes |
| `:common:option` | 룬워드 옵션 정의, 옵션 문구, 옵션 필터 칩 이름 |
| `:tracking` | Firebase Analytics 이벤트 추적 |
| `:test:fixture` | 단위 테스트 공통 도구 (MainCoroutineTestExtension) |
| `:benchmark` | Baseline Profile 생성, 시작 성능 측정, 릴리즈 화면 진입 테스트 |
| `:coding-convention` | Konsist로 네이밍과 ViewModel 규칙 검사 |
| `build-logic` | Gradle 컨벤션 플러그인 |

## 기술 스택
- **UI**: Jetpack Compose, Material 3, Navigation Compose (type-safe route)
- **아키텍처**: 멀티 모듈, data/domain/presentation 계층
- **DI**: Hilt
- **비동기**: Kotlin Coroutines
- **데이터**: Cloud Firestore, Firebase Remote Config, Room, kotlinx.serialization
- **Firebase**: Analytics, Crashlytics, Performance, App Check (Play Integrity), Cloud Messaging
- **광고**: AdMob, User Messaging Platform (GDPR 동의)
- **성능**: Baseline Profile, Macrobenchmark
- **테스트/품질**: JUnit 5, MockK, AssertJ, Robolectric, Compose UI Test, Konsist, detekt, ktlint, JaCoCo
