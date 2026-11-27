import com.android.build.api.dsl.ApplicationExtension
import com.itexico.android_native.buildlogic.configureCompose
import com.itexico.android_native.buildlogic.configureKotlinAndroid
import com.itexico.android_native.buildlogic.libs
import com.itexico.android_native.buildlogic.pluginId
import com.itexico.android_native.buildlogic.version
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** Configures the `:app` module: Android application + Compose. */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("android-application"))

            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(this)
                configureCompose(this)
                defaultConfig.targetSdk = libs.version("targetSdk").toInt()
                defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
        }
    }
}
