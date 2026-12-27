plugins {
    alias(libs.plugins.runewords.android.feature)
    alias(libs.plugins.kotlinx.serialization)
}

android {
    namespace = "com.beok.runewords.info"
}

dependencies {
    api(libs.compose.runtime)
    implementation(libs.compose.material.icons.core)
}
