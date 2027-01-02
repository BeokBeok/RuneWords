plugins {
    alias(libs.plugins.runewords.android.feature)
    alias(libs.plugins.runewords.android.viewmodel)
    alias(libs.plugins.kotlinx.serialization)
}

android {
    namespace = "com.beok.runewords.notification"
}

dependencies {
    implementation(libs.firebase.messaging)

    implementation(libs.activity.compose)
}
