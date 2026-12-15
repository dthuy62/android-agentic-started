import com.android.build.api.dsl.LibraryExtension
import com.example.agenticstarter.buildlogic.configureKotlinAndroid
import com.example.agenticstarter.buildlogic.configureStaticAnalysis
import com.example.agenticstarter.buildlogic.lib
import com.example.agenticstarter.buildlogic.libs
import com.example.agenticstarter.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("android-library"))
        extensions.configure<LibraryExtension> {
            configureKotlinAndroid(this)
            testOptions.targetSdk = 37
            lint.targetSdk = 37
        }
        configureStaticAnalysis()
        dependencies {
            "testImplementation"(libs.lib("junit"))
            "testImplementation"(libs.lib("kotlinx-coroutines-test"))
        }
    }
}
