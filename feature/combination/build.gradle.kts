plugins {
    alias(libs.plugins.runewords.android.feature)
    alias(libs.plugins.runewords.android.library.room)
    alias(libs.plugins.runewords.android.kotlinx.serialization)
    id("com.joetr.compose.guard")
}

android {
    namespace = "com.beok.runewords.combination"

    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    implementation(project(":common:option"))
    api(libs.compose.runtime)
    api(libs.compose.material3)
    implementation(libs.core.ktx)
    implementation(libs.compose.material.icons.core)

    implementation(libs.firebase.firestore)

    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.kotlinx.collections.immutable)

    testImplementation(project(":test:fixture"))
    // Room DAO의 실제 SQL과 Compose 화면을 JVM에서 실행한다. Robolectric은 JUnit4 러너라 vintage 엔진을 함께 쓴다.
    testImplementation(libs.bundles.robolectric.test)
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
    testRuntimeOnly(libs.junit.vintage.engine)
}
