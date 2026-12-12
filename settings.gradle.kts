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
    versionCatalogs {
        create("sdks") {
            from(files("gradle/sdks.versions.toml"))
        }
    }

    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

rootProject.name = "TiebaLite"
include(":app")
include(":core:common")
include(":core:data")
include(":core:data-test")
include(":core:database")
include(":core:designsystem")
include(":core:media")
include(":core:navigation")
include(":core:network")
include(":core:ui")

include(":macrobenchmark")
include(":material-color-utilities")
include(":placeholder")
