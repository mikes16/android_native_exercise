package com.itexico.android_native.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/** Bytecode level shared by every module. */
private val JAVA_VERSION = JavaVersion.VERSION_17

/**
 * Configuration shared by application and library modules.
 *
 * AGP 9 compiles Kotlin by itself ("built-in Kotlin"), so the `org.jetbrains.kotlin.android`
 * plugin is no longer applied and the Kotlin JVM target follows `compileOptions`.
 */
internal fun Project.configureKotlinAndroid(extension: CommonExtension) {
    extension.apply {
        compileSdk = libs.version("compileSdk").toInt()
        compileSdkMinor = libs.version("compileSdkMinor").toInt()
        defaultConfig.minSdk = libs.version("minSdk").toInt()

        compileOptions.sourceCompatibility = JAVA_VERSION
        compileOptions.targetCompatibility = JAVA_VERSION

        // Lets local unit tests call android.* stubs (e.g. Log) without crashing.
        testOptions.unitTests.isReturnDefaultValues = true
    }

    dependencies {
        add("testImplementation", libs.library("junit"))
        add("testImplementation", libs.library("kotlin-test"))
    }
}

/** Configuration for pure Kotlin modules (no Android framework available). */
internal fun Project.configureKotlinJvm() {
    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JAVA_VERSION
        targetCompatibility = JAVA_VERSION
    }
    extensions.configure<KotlinJvmProjectExtension> {
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
    }
}
