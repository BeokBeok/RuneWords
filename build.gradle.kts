
subprojects {
    apply(plugin = "org.jlleitschuh.gradle.ktlint")
    apply(plugin = "com.autonomousapps.dependency-analysis")
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.android.junit5) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.appdistribution) apply false
    alias(libs.plugins.firebase.perf) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.kotlinx.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.compose.guard) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.baselineprofile) apply false
    alias(libs.plugins.dependency.analysis)
}

dependencyAnalysis {
    structure {
        ignoreKtx(true)
    }
    issues {
        all {
            onUnusedDependencies {
                severity("fail")
                // 컨벤션 플러그인이 모든 대상 모듈에 일괄 추가하는 기본 의존성
                exclude(
                    "com.google.dagger:hilt-android",
                    "androidx.hilt:hilt-navigation-compose",
                    "org.junit.jupiter:junit-jupiter-api",
                    "org.assertj:assertj-core",
                    "de.mannodermaus.junit5:android-test-core",
                    // android-junit5 플러그인이 Compose UI 테스트 의존성을 보면 자동으로 추가한다.
                    "de.mannodermaus.junit5:android-test-compose"
                )
            }
            onIncorrectConfiguration {
                severity("fail")
                // 컨벤션 플러그인이 일괄 추가한다. Robolectric(JUnit4) 테스트만 있는 모듈에서는 runtime-only로 지적된다.
                exclude("org.junit.jupiter:junit-jupiter-api")
            }
            onUsedTransitiveDependencies {
                severity("warn")
            }
        }
        // feature 모듈은 :app만 참조하는 말단 모듈이라 api를 쓰지 않는다.
        subprojects.filter { it.path.startsWith(":feature:") }.forEach { feature ->
            project(feature.path) {
                onIncorrectConfiguration {
                    exclude(
                        "androidx.compose.runtime:runtime",
                        "androidx.compose.material3:material3"
                    )
                }
            }
        }
        project(":feature:info") {
            onUnusedDependencies {
                exclude(":tracking")
            }
        }
        // 랭킹 화면의 클릭은 순위 자기강화를 막기 위해 이벤트를 기록하지 않는다.
        project(":feature:ranking") {
            onUnusedDependencies {
                exclude(":tracking")
            }
        }
        project(":feature:notification") {
            onUnusedDependencies {
                exclude(":tracking", ":common:model")
            }
        }
    }
}
