plugins {
    id("lamp.publishing-conventions")
}

dependencies {
    implementation(projects.common)
    implementation(projects.brigadier)
    compileOnly(projects.internalPaperStubs) {
        exclude(module = "spigot-api")
        exclude(module = "brigadier")
    }
    compileOnly(libs.paper.api) {
        exclude(module = "spigot-api")
        exclude(module = "adventure")
    }
    compileOnly(libs.spigot.api)
    compileOnly(libs.brigadier)
    compileOnly(libs.adventure.platform.bukkit)
}
