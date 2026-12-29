pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
        maven("https://packages.jetbrains.team/maven/p/kpm/public/")
        maven("https://www.jetbrains.com/intellij-repository/releases")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.10.0"
}

rootProject.name = "adbpad"

include(":app")
include(":core:util")
include(":core:domain")
include(":core:data")
include(":core:ui")
include(":feature:main")
include(":feature:command")
include(":feature:text")
include(":feature:screenshot")
include(":feature:newdisplay")
include(":feature:appmanager")
include(":feature:setting")
include(":feature:devicesetting")
include(":feature:mirror")
