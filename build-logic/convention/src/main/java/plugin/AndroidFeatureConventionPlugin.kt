package plugin

import com.android.build.api.dsl.LibraryExtension
import extension.debugRuntimeOnly
import extension.implementation
import extension.libs
import extension.testImplementation
import extension.testRuntimeOnly
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

internal class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("runewords.android.library")
                apply("runewords.android.library.compose")
                apply("runewords.android.hilt")
                apply("runewords.android.junit")
                apply("runewords.android.detekt")
                apply("runewords.android.library.jacoco")
                apply("com.joetr.compose.guard")
            }

            extensions.configure<LibraryExtension> {
                testOptions.unitTests.isIncludeAndroidResources = true
            }

            dependencies {
                implementation(project(":common:model"))
                implementation(project(":common:resource"))
                implementation(project(":tracking"))

                implementation(libs.findBundle("compose").get())
                implementation(libs.findLibrary("navigation.compose").get())
                implementation(libs.findLibrary("hilt.navigation.compose").get())

                // Compose 화면과 Room DAO를 JVM에서 실행한다. Robolectric은 JUnit4 러너라 vintage 엔진을 함께 쓴다.
                testImplementation(libs.findBundle("robolectric.test").get())
                testImplementation(libs.findLibrary("compose.ui.test.junit4").get())
                debugRuntimeOnly(libs.findLibrary("compose.ui.test.manifest").get())
                testRuntimeOnly(libs.findLibrary("junit.vintage.engine").get())
            }
        }
    }
}
