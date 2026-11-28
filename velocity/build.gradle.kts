plugins {
    id("lamp.publishing-conventions")
}

dependencies {
    implementation(projects.common)
    implementation(projects.brigadier)
    compileOnly(libs.velocity.api)
}
