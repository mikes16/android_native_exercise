// Feature: details of a single movie. It does not depend on :feature:movies; it only receives the
// movie id through its navigation key and loads everything else from its own repository.
plugins {
    alias(libs.plugins.popmovies.android.feature)
}

android {
    namespace = "com.itexico.android_native.feature.moviedetail"
    resourcePrefix = "moviedetail_"
}
