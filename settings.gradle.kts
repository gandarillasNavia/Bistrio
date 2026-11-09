rootProject.name = "Bistrio"

pluginManagement {
    plugins {
        id("dev.detekt") version "2.0.0-alpha.6"
    }
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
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
        mavenLocal() // sistema de diseño publicado en Maven local (HU-12)
        mavenCentral()
    }
}

include(":androidApp")
include(":shared")
