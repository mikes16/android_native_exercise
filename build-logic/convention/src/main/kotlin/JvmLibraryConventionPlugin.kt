import com.itexico.android_native.buildlogic.configureKotlinJvm
import com.itexico.android_native.buildlogic.libs
import com.itexico.android_native.buildlogic.library
import com.itexico.android_native.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Pure Kotlin module: no Android framework, compiles and tests faster. */
class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("kotlin-jvm"))
            configureKotlinJvm()

            dependencies {
                add("testImplementation", libs.library("junit"))
                add("testImplementation", libs.library("kotlin-test"))
            }
        }
    }
}
