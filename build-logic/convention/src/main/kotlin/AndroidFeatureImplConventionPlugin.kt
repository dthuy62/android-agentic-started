import com.example.agenticstarter.buildlogic.lib
import com.example.agenticstarter.buildlogic.libs
import com.example.agenticstarter.buildlogic.pluginId
import io.github.takahirom.roborazzi.RoborazziExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/**
 * A feature's screens and ViewModels. Depends on core and on other features' api modules, never their impl.
 * Comes with JVM Compose tests (Robolectric) and screenshot baselines in `src/test/screenshots/`.
 */
class AndroidFeatureImplConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("agentic.android.library.compose")
        pluginManager.apply("agentic.hilt")
        pluginManager.apply(libs.pluginId("roborazzi"))
        extensions.configure<RoborazziExtension> { outputDir.set(file("src/test/screenshots")) }
        dependencies {
            "implementation"(project(":core:ui"))
            "implementation"(project(":core:designsystem"))
            "implementation"(project(":core:domain"))
            "implementation"(project(":core:navigation"))
            "implementation"(libs.lib("androidx-compose-material-icons-core"))
            "implementation"(libs.lib("androidx-lifecycle-runtime-compose"))
            "implementation"(libs.lib("androidx-lifecycle-viewmodel-compose"))
            "implementation"(libs.lib("hilt-navigation-compose"))
            "implementation"(libs.lib("kotlinx-collections-immutable"))

            "testImplementation"(project(":core:testing"))
            "testImplementation"(libs.lib("robolectric"))
            "testImplementation"(libs.lib("roborazzi"))
            "testImplementation"(libs.lib("roborazzi-compose"))
            "testImplementation"(libs.lib("roborazzi-junit-rule"))
            "testImplementation"(libs.lib("androidx-compose-ui-test-junit4"))
            "debugImplementation"(libs.lib("androidx-compose-ui-test-manifest"))
        }
    }
}
