import com.android.build.api.dsl.ApplicationExtension
import com.example.agenticstarter.buildlogic.configureKotlinAndroid
import com.example.agenticstarter.buildlogic.configureStaticAnalysis
import com.example.agenticstarter.buildlogic.libs
import com.example.agenticstarter.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("android-application"))
        pluginManager.apply(libs.pluginId("kotlin-compose"))
        extensions.configure<ApplicationExtension> {
            configureKotlinAndroid(this)
            defaultConfig.targetSdk = 37
            buildFeatures.compose = true
        }
        configureStaticAnalysis()
    }
}
