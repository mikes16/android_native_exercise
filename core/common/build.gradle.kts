// Pure Kotlin: types shared by every layer (results, errors, dispatchers). No Android allowed here.
plugins {
    alias(libs.plugins.popmovies.jvm.library)
    alias(libs.plugins.popmovies.hilt)
}

dependencies {
    api(libs.kotlinx.coroutines.core)
}
