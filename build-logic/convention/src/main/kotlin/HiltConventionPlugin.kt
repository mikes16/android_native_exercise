import com.itexico.android_native.buildlogic.libs
import com.itexico.android_native.buildlogic.library
import com.itexico.android_native.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * Adds Hilt with KSP. Works for both Android and pure Kotlin modules: the JVM flavour only needs
 * `hilt-core`, while Android modules also get the Hilt Gradle plugin and `hilt-android`.
 */
class HiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("ksp"))
            dependencies {
                add("ksp", libs.library("hilt-compiler"))
            }

            pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
                dependencies {
                    add("implementation", libs.library("hilt-core"))
                }
            }

            listOf("com.android.application", "com.android.library").forEach { androidPlugin ->
                pluginManager.withPlugin(androidPlugin) {
                    pluginManager.apply(libs.pluginId("hilt"))
                    dependencies {
                        add("implementation", libs.library("hilt-android"))
                    }
                }
            }
        }
    }
}
