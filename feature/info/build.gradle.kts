plugins {
    alias(libs.plugins.runewords.android.feature)
    alias(libs.plugins.kotlinx.serialization)
    id("com.joetr.compose.guard")
}

android {
    namespace = "com.beok.runewords.info"

    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    api(libs.compose.runtime)
    implementation(libs.compose.material.icons.core)

    // Compose 화면을 Robolectric으로 JVM에서 그린다. Robolectric은 JUnit4 러너라 vintage 엔진을 함께 쓴다.
    testImplementation(libs.bundles.robolectric.test)
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
    testRuntimeOnly(libs.junit.vintage.engine)
}
