// Application shell: hosts the theme and the navigation graph that connects the features.
plugins {
    alias(libs.plugins.popmovies.android.application)
    alias(libs.plugins.popmovies.hilt)
}

android {
    namespace = "com.itexico.android_native"

    defaultConfig {
        applicationId = "com.itexico.android_native"
        versionCode = 1
        versionName = "1.0"
    }

    androidResources {
        // Generates locales_config.xml from the values-* folders so users can pick the app
        // language from system settings (Android 13+).
        generateLocaleConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(projects.feature.moviedetail)
    implementation(projects.feature.movies)

    implementation(libs.androidx.activity.compose)
    implementation(libs.coil)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3.adaptive.navigation3)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
}
