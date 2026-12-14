import com.android.build.api.dsl.LibraryExtension
import com.example.agenticstarter.buildlogic.lib
import com.example.agenticstarter.buildlogic.libs
import com.example.agenticstarter.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidLibraryComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("agentic.android.library")
        pluginManager.apply(libs.pluginId("kotlin-compose"))
        extensions.configure<LibraryExtension> { buildFeatures.compose = true }
        dependencies {
            val bom = platform(libs.lib("androidx-compose-bom"))
            "implementation"(bom)
            "testImplementation"(bom)
            "implementation"(libs.lib("androidx-compose-ui-tooling-preview"))
            "debugImplementation"(libs.lib("androidx-compose-ui-tooling"))
        }
    }
}
