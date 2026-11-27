import java.util.Properties

// HTTP stack shared by the features: OkHttp/Retrofit setup, the Coil image loader, TMDB
// configuration (API key, image URLs) and error mapping.
plugins {
    alias(libs.plugins.popmovies.android.library)
    alias(libs.plugins.popmovies.hilt)
    alias(libs.plugins.kotlin.serialization)
}

/**
 * The TMDB key is never committed: it is read from `local.properties` (ignored by git) or from the
 * `TMDB_API_KEY` environment variable on CI. When it is missing the app falls back to mock data.
 */
val tmdbApiKey: String = Properties()
    .apply {
        val localProperties = rootProject.file("local.properties")
        if (localProperties.exists()) localProperties.inputStream().use(::load)
    }
    .getProperty("TMDB_API_KEY")
    ?.takeIf { it.isNotBlank() }
    ?: providers.environmentVariable("TMDB_API_KEY").orNull.orEmpty()

android {
    namespace = "com.itexico.android_native.core.network"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "TMDB_API_KEY", "\"$tmdbApiKey\"")
    }
}

dependencies {
    api(projects.core.common)
    api(libs.kotlinx.serialization.json)
    api(libs.okhttp)
    api(libs.retrofit)

    implementation(libs.coil)
    implementation(libs.coil.network.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.retrofit.converter.kotlinx.serialization)

    testImplementation(libs.kotlinx.coroutines.test)

    constraints {
        // Coil brings lifecycle-runtime 2.9; align it with the version the rest of the app uses,
        // whose lint checks are compatible with the current Android Gradle Plugin.
        implementation(libs.androidx.lifecycle.runtime)
    }
}
