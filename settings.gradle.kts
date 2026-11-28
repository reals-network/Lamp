pluginManagement {
    repositories {
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}

rootProject.name = "lamp"

include("common")
include("bukkit")
include("bungee")
include("brigadier")
include("velocity")
include("internal-paper-stubs")
