package plugin

import extension.implementation
import extension.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/**
 * 룬워드 데이터를 Firestore에서 읽고 Room에 저장하는 feature 모듈이 함께 쓰는 의존성.
 */
internal class AndroidFeatureRuneWordConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("runewords.android.library.room")
                apply("runewords.android.kotlinx.serialization")
            }

            dependencies {
                implementation(project(":common:option"))
                implementation(libs.findLibrary("core.ktx").get())
                implementation(libs.findLibrary("firebase.firestore").get())
            }
        }
    }
}
