plugins {
    alias(libs.plugins.runewords.android.feature)
    alias(libs.plugins.runewords.android.viewmodel)
    alias(libs.plugins.runewords.android.kotlinx.serialization)
}

android {
    namespace = "com.beok.runewords.ranking"
}

dependencies {
    implementation(libs.firebase.config)

    implementation(libs.kotlinx.collections.immutable)
}
