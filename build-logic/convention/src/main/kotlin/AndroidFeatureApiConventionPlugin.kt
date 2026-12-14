import com.example.agenticstarter.buildlogic.libs
import com.example.agenticstarter.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/** A feature's public face: its navigation keys and nothing else, so other features can open it. */
class AndroidFeatureApiConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("agentic.android.library")
        pluginManager.apply(libs.pluginId("kotlin-serialization"))
        dependencies {
            "api"(project(":core:navigation"))
        }
    }
}
