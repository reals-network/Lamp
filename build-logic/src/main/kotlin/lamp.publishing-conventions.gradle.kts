plugins {
    id("lamp.java-conventions")
    id("com.vanniktech.maven.publish")
}

mavenPublishing {
    coordinates(artifactId = "lamp.${project.name}")

    pom {
        name = "Lamp"
        description = "A modern annotation-driven commands framework for Java"
        inceptionYear = "2024"
        url = "https://github.com/reals-network/Lamp/"
        licenses {
            license {
                name = "MIT"
                url = "https://mit-license.org/"
                distribution = "https://mit-license.org/"
            }
        }
        developers {
            developer {
                id = "revxrsal"
                name = "Revxrsal"
                url = "https://github.com/Revxrsal/"
            }
            developer {
                id = "reals"
                name = "Reals development team"
                url = "https://github.com/reals-network/"
            }
        }
        scm {
            url = "https://github.com/reals-network/Lamp/"
            connection = "scm:git:git://github.com/reals-network/Lamp.git"
            developerConnection = "scm:git:ssh://git@github.com/reals-network/Lamp.git"
        }
    }

    // Only sign when a signing key is configured, so publishing to the Reals repository works without one.
    if (providers.gradleProperty("signingInMemoryKey").isPresent || providers.gradleProperty("signing.keyId").isPresent) {
        signAllPublications()
    }
}

publishing {
    repositories {
        maven {
            name = "reals"
            val isSnapshot = version.toString().endsWith("-SNAPSHOT")
            url = uri(
                if (isSnapshot) "https://maven.marioogg.dev/snapshots"
                else "https://maven.marioogg.dev/releases"
            )
            credentials {
                username = providers.environmentVariable("MAVEN_USERNAME").orNull
                password = providers.environmentVariable("MAVEN_PASSWORD").orNull
            }
        }
    }
}
