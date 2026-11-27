import com.android.build.api.dsl.LibraryExtension
import com.itexico.android_native.buildlogic.configureKotlinAndroid
import com.itexico.android_native.buildlogic.libs
import com.itexico.android_native.buildlogic.pluginId
import com.itexico.android_native.buildlogic.version
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** Base configuration for every Android library module (core and feature modules). */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("android-library"))

            extensions.configure<LibraryExtension> {
                configureKotlinAndroid(this)
                defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                // Libraries have no targetSdk of their own; these only affect tests and lint.
                val targetSdk = libs.version("targetSdk").toInt()
                testOptions.targetSdk = targetSdk
                lint.targetSdk = targetSdk
            }
        }
    }
}
