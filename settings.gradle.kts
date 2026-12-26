pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}
rootProject.name = "RuneWords"
include(
    ":app",
    ":common:model",
    ":common:resource",
    ":common:option",
    ":feature:home",
    ":feature:combination",
    ":feature:detail",
    ":feature:info",
    ":feature:ranking",
    ":feature:notification",
    ":benchmark",
    ":tracking",
    ":test:fixture",
    ":coding-convention"
)
