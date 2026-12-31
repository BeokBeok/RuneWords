import com.google.firebase.appdistribution.gradle.firebaseAppDistribution

plugins {
    alias(libs.plugins.runewords.android.application)
    alias(libs.plugins.runewords.android.application.compose)
    alias(libs.plugins.runewords.android.application.firebase)
    alias(libs.plugins.runewords.android.hilt)
    alias(libs.plugins.runewords.android.junit)
    id("org.jlleitschuh.gradle.ktlint")
    id("com.google.firebase.appdistribution")
    alias(libs.plugins.runewords.android.detekt)
    alias(libs.plugins.runewords.android.application.jacoco)
    id("com.joetr.compose.guard")
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "com.beok.runewords"

    buildFeatures {
        buildConfig = true
    }

    testOptions.unitTests.isIncludeAndroidResources = true

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            firebaseAppDistribution {
                artifactType = "APK"
                releaseNotesFile = "$rootDir/whatsnew/whatsnew-ko-KR"
                groups = "tester"
                serviceCredentialsFile = "$rootDir/firebase-app-distributor-services.json"
            }
        }
    }
}

dependencies {
    implementation(project(":common:resource"))
    implementation(project(":tracking"))
    implementation(project(":feature:home"))
    implementation(project(":feature:combination"))
    implementation(project(":feature:detail"))
    implementation(project(":feature:info"))
    implementation(project(":feature:ranking"))
    implementation(project(":feature:notification"))

    implementation(libs.bundles.compose)
    implementation(libs.activity.compose)
    implementation(libs.navigation.compose)
    implementation(libs.lifecycle.runtime.compose)

    implementation(libs.core.ktx)
    implementation(libs.core.splashscreen)
    implementation(libs.timber)

    implementation(libs.play.services.ads)
    implementation(libs.user.messaging.platform)
    implementation(libs.play.review.ktx)
    implementation(libs.play.update.ktx)

    implementation(libs.startup.runtime)
    runtimeOnly(libs.profileinstaller)

    baselineProfile(project(":benchmark"))

    testImplementation(project(":test:fixture"))
    // 실제 NavController로 화면 이동을 검사한다. Robolectric은 JUnit4 러너라 vintage 엔진을 함께 쓴다.
    testImplementation(libs.bundles.robolectric.test)
    testImplementation(libs.compose.ui.test.junit4)
    testRuntimeOnly(libs.junit.vintage.engine)
}
