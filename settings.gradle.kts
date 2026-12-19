// Source: https://github.com/MorpheApp/morphe-patches-template/blob/14c57f5ed8013ca20bc8e39b0b5fd558a859331e/settings.gradle.kts
// Modified by https://github.com/k4z3x0r/kazexor-patches
System.setProperty("user.timezone", "UTC")
java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("UTC"))

rootProject.name = "kazexor-patches"

pluginManagement {
    repositories {
        gradlePluginPortal {
            content {
                excludeGroupByRegex("com\\.android(\\..*)?")
                excludeGroupByRegex("androidx\\..*")
            }
        }
        google()
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}
