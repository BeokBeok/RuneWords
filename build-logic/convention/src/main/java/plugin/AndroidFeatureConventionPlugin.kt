package plugin

import com.android.build.api.dsl.LibraryExtension
import extension.debugRuntimeOnly
import extension.implementation
import extension.libs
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
                apply("runewords.android.screen")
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
                implementation(libs.findLibrary("hilt.navigation.compose").get())

                debugRuntimeOnly(libs.findLibrary("compose.ui.test.manifest").get())
            }
        }
    }
}
