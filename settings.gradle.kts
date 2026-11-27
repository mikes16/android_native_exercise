pluginManagement {
    // Convention plugins shared by every module (build-logic/convention).
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    // Modules must not declare their own repositories: everything is resolved from here.
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "PopMovies"

// Lets modules declare dependencies as `projects.core.network` instead of `project(":core:network")`.
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":app")

// Shared building blocks. Owned by a platform team and expected to change rarely.
include(":core:common")
include(":core:designsystem")
include(":core:network")
include(":core:testing")

// One module per feature. Each one contains its own data, domain and presentation layers,
// so a team can work on a feature end to end without touching another team's code.
include(":feature:movies")
include(":feature:moviedetail")
