package config

import com.android.build.api.artifact.ScopedArtifact
import com.android.build.api.variant.AndroidComponentsExtension
import com.android.build.api.variant.ScopedArtifacts
import extension.libs
import java.util.Locale
import org.gradle.api.Project
import org.gradle.api.file.Directory
import org.gradle.api.file.RegularFile
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import org.gradle.testing.jacoco.plugins.JacocoPluginExtension
import org.gradle.testing.jacoco.plugins.JacocoTaskExtension
import org.gradle.testing.jacoco.tasks.JacocoReport

/**
 * 단위 테스트가 실행하는 최종 클래스(ASM 변환 포함)로 리포트를 만든다.
 * firebase-perf 같은 ASM 변환을 거치면 클래스가 달라져, 컴파일 출력으로 만든 리포트는 커버리지가 0이 된다.
 */
internal abstract class AndroidJacocoReport : JacocoReport() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val variantJars: ListProperty<RegularFile>

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val variantDirectories: ListProperty<Directory>
}

private fun String.capitalized(): String =
    replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }

private val coverageExclusions = listOf(
    "**/R.class",
    "**/R\$*.class",
    "**/BuildConfig.*",
    "**/Manifest*.*",
    "**/Lambda$*.class",
    "**/Lambda.class",
    "**/*Lambda.class",
    "**/*Lambda*.class",
    "**/*_MembersInjector.*",
    "**/injector/**/*.*",
    "**/Dagger*Component.*",
    "**/Dagger*Component*",
    "**/*Dagger*.*",
    "**/*Module_*Factory.*",
    "**/*_Provide*Factory*.*",
    "**/*_Factory.*",
    "**/*Factory.*",
    "**/*$*$*.*",
    "**/*Activity*.*",
    "**/*Application*.*",
    "**/*Ext*.*",
    "**/*Screen*.*",
    "**/di/*.*",
    "**/ui/*.*",
    "**/navigation/*.*",
    "**/*DAO*.*",
    "**/*Database*.*",
    "**/*TypeConverter*.*"
)

internal fun Project.configureJacoco(
    androidComponentsExtension: AndroidComponentsExtension<*, *, *>,
) {
    configure<JacocoPluginExtension> {
        toolVersion = libs.findVersion("jacoco")
            .get()
            .toString()
    }

    val jacocoTestReport = tasks.register("jacocoTestReport")

    val debugSelector = androidComponentsExtension.selector().withBuildType("debug")
    androidComponentsExtension.onVariants(debugSelector) { variant ->
        val testTaskName = "test${variant.name.capitalized()}UnitTest"

        val reportTask =
            tasks.register("jacoco${testTaskName.capitalized()}Report", AndroidJacocoReport::class) {
                dependsOn(testTaskName)

                reports {
                    xml.required.set(true)
                    html.required.set(true)
                }

                classDirectories.setFrom(files(variantDirectories).asFileTree.matching { exclude(coverageExclusions) })

                sourceDirectories.setFrom(files("$projectDir/src/main/java"))
                executionData.setFrom(file("${layout.buildDirectory.get().asFile.path}/jacoco/$testTaskName.exec"))
            }

        variant.artifacts
            .forScope(ScopedArtifacts.Scope.PROJECT)
            .use(reportTask)
            .toGet(ScopedArtifact.CLASSES, AndroidJacocoReport::variantJars, AndroidJacocoReport::variantDirectories)

        jacocoTestReport.configure {
            dependsOn(reportTask)
        }
    }

    tasks.withType<Test>().configureEach {
        configure<JacocoTaskExtension> {
            // Required for JDK 11 with the above
            // https://github.com/gradle/gradle/issues/5184#issuecomment-391982009
            excludes = listOf("jdk.internal.*")
            // Robolectric이 직접 불러오는 클래스도 커버리지에 넣는다.
            isIncludeNoLocationClasses = true
        }
    }
}
