// Feature: grid of movies sorted by popularity or rating. Layers live in data/, domain/ and
// presentation/ packages; only the navigation/ package is public.
plugins {
    alias(libs.plugins.popmovies.android.feature)
}

android {
    namespace = "com.itexico.android_native.feature.movies"
    resourcePrefix = "movies_"
}

dependencies {
    implementation(libs.androidx.datastore.preferences)
}
