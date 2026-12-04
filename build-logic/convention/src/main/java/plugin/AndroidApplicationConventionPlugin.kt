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
                    // CI가 -PversionCode, -PversionName으로 넘긴다.
                    // 로컬 빌드는 마지막 수동 배포(3.10.0, 12199) 값을 써서 설치된 앱보다 낮아지지 않게 한다.
                    versionCode = providers.gradleProperty("versionCode").orNull?.toInt() ?: 12199
                    versionName = providers.gradleProperty("versionName").orNull ?: "3.10.0"
                }
            }
        }
    }
}
