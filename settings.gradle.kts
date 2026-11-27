pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        maven("https://packages.jetbrains.team/maven/p/kt/dev")
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        maven("https://packages.jetbrains.team/maven/p/kt/dev")
        mavenCentral()
    }
}

rootProject.name = "weatherdrive-app"
include(":composeApp")
include(":api")
include(":sharedUi")
include(":androidApp")

includeBuild("submodules/radioplayer-kt")
includeBuild("submodules/expandable-player-kt")
