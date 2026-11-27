// Material 3 theme, icons and reusable composables. Exposes Compose Material 3 to its consumers.
plugins {
    alias(libs.plugins.popmovies.android.library.compose)
}

android {
    namespace = "com.itexico.android_native.core.designsystem"
    // Resources of all modules are merged into one namespace; the prefix avoids collisions.
    resourcePrefix = "ds_"
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.ui)

    implementation(projects.core.common)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
