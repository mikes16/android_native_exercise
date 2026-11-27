package com.itexico.android_native.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Enables Jetpack Compose and adds the dependencies every Compose module needs. */
internal fun Project.configureCompose(extension: CommonExtension) {
    pluginManager.apply(libs.pluginId("kotlin-compose"))

    extension.buildFeatures.compose = true

    dependencies {
        val bom = platform(libs.library("androidx-compose-bom"))
        add("implementation", bom)
        add("androidTestImplementation", bom)

        add("implementation", libs.library("androidx-compose-ui-tooling-preview"))
        add("debugImplementation", libs.library("androidx-compose-ui-tooling"))

        add("androidTestImplementation", libs.library("androidx-compose-ui-test-junit4"))
        add("androidTestImplementation", libs.library("androidx-test-ext-junit"))
        add("androidTestImplementation", libs.library("androidx-test-runner"))
        // Registers the empty activity used by createComposeRule() in instrumented tests.
        add("debugImplementation", libs.library("androidx-compose-ui-test-manifest"))
    }
}
