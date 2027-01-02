package plugin

import extension.implementation
import extension.libs
import extension.testImplementation
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/**
 * ViewModel의 상태를 화면에서 수집하고 코루틴 테스트를 하는 모듈이 함께 쓰는 의존성.
 */
internal class AndroidViewModelConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            dependencies {
                implementation(libs.findLibrary("lifecycle.runtime.compose").get())
                testImplementation(project(":test:fixture"))
            }
        }
    }
}
