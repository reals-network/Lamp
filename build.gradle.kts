// Load shared plugins once in the root classloader so all subprojects use the same plugin classes.
plugins {
    alias(libs.plugins.kotlin.jvm) apply false
    id("lamp.publishing-conventions") apply false
}
