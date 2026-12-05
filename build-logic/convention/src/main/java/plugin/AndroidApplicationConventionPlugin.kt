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
                    // 속성이 없으면 HEAD에서 가장 가까운 x.y.z 또는 vx.y.z 태그를 쓴다. 앞의 v는 뗀다.
                    // 태그가 없으면(얕은 clone 등) 마지막 수동 배포 값 3.10.0을 쓴다.
                    versionCode = providers.gradleProperty("versionCode").orNull?.toInt() ?: 12199
                    versionName = providers.gradleProperty("versionName").orNull
                        ?: providers.exec {
                            commandLine(
                                "git", "describe", "--tags", "--abbrev=0",
                                "--match", "[0-9]*.[0-9]*.[0-9]*",
                                "--match", "v[0-9]*.[0-9]*.[0-9]*",
                                // 3.13.0-beta1처럼 숫자와 점 밖의 문자가 있는 태그는 뺀다.
                                "--exclude", "[0-9]*[!0-9.]*",
                                "--exclude", "v*[!0-9.]*",
                            )
                            isIgnoreExitValue = true
                        }.standardOutput.asText.get().trim().removePrefix("v").ifEmpty { "3.10.0" }
                }
            }
        }
    }
}
