import com.example.agenticstarter.buildlogic.configureKotlinJvm
import com.example.agenticstarter.buildlogic.configureStaticAnalysis
import com.example.agenticstarter.buildlogic.lib
import com.example.agenticstarter.buildlogic.libs
import com.example.agenticstarter.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Pure Kotlin: no Android types can reach code in these modules (model, common, domain). */
class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("kotlin-jvm"))
        configureKotlinJvm()
        configureStaticAnalysis()
        // The verify command runs `testDebugUnitTest` in every module; here that name runs the JVM `test` task.
        tasks.register("testDebugUnitTest") { dependsOn("test") }
        dependencies {
            "testImplementation"(libs.lib("junit"))
            "testImplementation"(libs.lib("kotlinx-coroutines-test"))
        }
    }
}
