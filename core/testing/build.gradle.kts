// Test helpers shared by the unit tests of every module.
plugins {
    alias(libs.plugins.popmovies.jvm.library)
}

dependencies {
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
