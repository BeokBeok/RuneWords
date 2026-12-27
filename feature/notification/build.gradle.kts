plugins {
    alias(libs.plugins.runewords.android.feature)
    alias(libs.plugins.kotlinx.serialization)
}

android {
    namespace = "com.beok.runewords.notification"
}

dependencies {
    api(libs.compose.runtime)

    implementation(libs.firebase.messaging)

    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.compose)

    testImplementation(project(":test:fixture"))
}
