plugins {
    alias(libs.plugins.runewords.android.library)
    alias(libs.plugins.runewords.android.junit)
    // CI는 jacocoTestReport로 테스트를 실행한다. 이 플러그인이 없으면 Konsist 테스트가 CI에서 돌지 않는다.
    alias(libs.plugins.runewords.android.library.jacoco)
}

android {
    namespace = "com.beok.runewords.coding.convention"
}

dependencies {
    testImplementation(libs.konsist)
    testImplementation(libs.lifecycle.viewmodel)
    testImplementation(libs.room.common)
}
