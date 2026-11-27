import com.android.build.api.dsl.LibraryExtension
import com.itexico.android_native.buildlogic.configureCompose
import com.itexico.android_native.buildlogic.libs
import com.itexico.android_native.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** Android library that renders UI with Jetpack Compose. */
class AndroidLibraryComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("popmovies-android-library"))

            extensions.configure<LibraryExtension> {
                configureCompose(this)
            }
        }
    }
}
