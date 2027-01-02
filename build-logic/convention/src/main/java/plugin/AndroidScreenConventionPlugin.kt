package plugin

import extension.implementation
import extension.libs
import extension.testImplementation
import extension.testRuntimeOnly
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/**
 * 화면을 그리거나 연결하는 모듈(:app, :feature)이 함께 쓰는 의존성.
 */
internal class AndroidScreenConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            dependencies {
                implementation(project(":common:resource"))
                implementation(project(":tracking"))

                implementation(libs.findBundle("compose").get())
                implementation(libs.findLibrary("navigation.compose").get())

                // Robolectric은 JUnit4 러너라 vintage 엔진을 함께 쓴다.
                testImplementation(libs.findBundle("robolectric.test").get())
                testImplementation(libs.findLibrary("compose.ui.test.junit4").get())
                testRuntimeOnly(libs.findLibrary("junit.vintage.engine").get())
            }
        }
    }
}
