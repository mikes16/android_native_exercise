dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
    // Reuse the root version catalog so plugin versions are defined in a single place.
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include(":convention")
