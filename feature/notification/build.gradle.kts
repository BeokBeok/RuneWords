plugins {
    alias(libs.plugins.runewords.android.feature)
    alias(libs.plugins.kotlinx.serialization)
    id("com.joetr.compose.guard")
}

android {
    namespace = "com.beok.runewords.notification"

    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    api(libs.compose.runtime)

    implementation(libs.firebase.messaging)

    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.compose)

    testImplementation(project(":test:fixture"))
    // Compose 화면을 JVM에서 실행한다. Robolectric은 JUnit4 러너라 vintage 엔진을 함께 쓴다.
    testImplementation(libs.bundles.robolectric.test)
    testImplementation(libs.compose.ui.test.junit4)
    debugRuntimeOnly(libs.compose.ui.test.manifest)
    testRuntimeOnly(libs.junit.vintage.engine)
}
