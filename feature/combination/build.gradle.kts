plugins {
    alias(libs.plugins.runewords.android.feature)
    alias(libs.plugins.runewords.android.feature.runeword)
    alias(libs.plugins.runewords.android.viewmodel)
}

android {
    namespace = "com.beok.runewords.combination"
}

dependencies {
    implementation(libs.compose.material.icons.core)
    implementation(libs.kotlinx.collections.immutable)
}
