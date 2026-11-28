plugins {
    id("lamp.publishing-conventions")
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    compileOnly(kotlin("stdlib"))
}
