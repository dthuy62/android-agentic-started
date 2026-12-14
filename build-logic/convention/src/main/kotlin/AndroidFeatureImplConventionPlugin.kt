import com.example.agenticstarter.buildlogic.lib
import com.example.agenticstarter.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/** A feature's screens and ViewModels. Depends on core and on other features' api modules, never their impl. */
class AndroidFeatureImplConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("agentic.android.library.compose")
        pluginManager.apply("agentic.hilt")
        dependencies {
            "implementation"(project(":core:ui"))
            "implementation"(project(":core:designsystem"))
            "implementation"(project(":core:domain"))
            "implementation"(libs.lib("androidx-lifecycle-runtime-compose"))
            "implementation"(libs.lib("androidx-lifecycle-viewmodel-compose"))
            "implementation"(libs.lib("hilt-navigation-compose"))
            "implementation"(libs.lib("androidx-navigation3-runtime"))
            "implementation"(libs.lib("kotlinx-collections-immutable"))
            "testImplementation"(project(":core:testing"))
        }
    }
}
