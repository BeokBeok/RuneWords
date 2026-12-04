package plugin

import com.android.build.api.dsl.ApplicationExtension
import config.configureKotlinAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

internal class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")

            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(this)

                with(defaultConfig) {
                    applicationId = "com.beok.runewords"
                    targetSdk = 36
                    // CI가 -PversionCode, -PversionName으로 넘긴다. 로컬 빌드는 기본값을 쓴다.
                    versionCode = providers.gradleProperty("versionCode").orNull?.toInt() ?: 1
                    versionName = providers.gradleProperty("versionName").orNull ?: "0.0.0-local"
                }
            }
        }
    }
}
