plugins {
    id("lamp.publishing-conventions")
}

dependencies {
    compileOnly(libs.spigot.api)
    compileOnly(libs.brigadier)
    compileOnly(libs.adventure.api)
}
