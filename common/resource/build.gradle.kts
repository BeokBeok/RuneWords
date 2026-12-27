plugins {
    alias(libs.plugins.runewords.android.library)
    alias(libs.plugins.runewords.android.library.compose)
    alias(libs.plugins.runewords.android.junit)
    alias(libs.plugins.runewords.android.detekt)
    alias(libs.plugins.runewords.android.library.jacoco)
}

android {
    namespace = "com.beok.runewords.common.resource"
}

dependencies {
    // 공개 확장 프로퍼티의 수신 타입이 Rune이다.
    api(project(":common:model"))

    api(platform(libs.compose.bom))
    api(libs.compose.runtime)
    api(libs.bundles.compose)
    implementation(libs.core.splashscreen)

    implementation(libs.material)
}
