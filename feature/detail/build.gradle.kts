plugins {
    alias(libs.plugins.runewords.android.feature)
    alias(libs.plugins.runewords.android.library.room)
    alias(libs.plugins.runewords.android.kotlinx.serialization)
}

android {
    namespace = "com.beok.runewords.detail"
}

dependencies {
    implementation(project(":common:option"))
    api(libs.compose.runtime)
    implementation(libs.core.ktx)
    implementation(libs.lifecycle.runtime.compose)

    implementation(libs.firebase.firestore)

    testImplementation(project(":test:fixture"))
}
