plugins {
    alias(libs.plugins.runewords.android.feature)
    alias(libs.plugins.runewords.android.library.room)
    alias(libs.plugins.runewords.android.kotlinx.serialization)
    id("com.joetr.compose.guard")
}

android {
    namespace = "com.beok.runewords.detail"

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(project(":common:option"))
    api(libs.compose.runtime)
    implementation(libs.core.ktx)
    implementation(libs.constraintlayout.compose)
    implementation(libs.lifecycle.runtime.compose)

    implementation(libs.play.services.ads)

    implementation(libs.firebase.firestore)

    testImplementation(project(":test:fixture"))
}
