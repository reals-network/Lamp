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

    publishToMavenCentral()
    signAllPublications()
}
