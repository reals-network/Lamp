plugins {
    id("lamp.publishing-conventions")
}

dependencies {
    implementation(projects.common)
    compileOnly(libs.brigadier)
    testImplementation(libs.brigadier)
}
