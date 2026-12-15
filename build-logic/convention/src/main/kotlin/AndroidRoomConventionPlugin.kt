import androidx.room3.gradle.RoomExtension
import com.example.agenticstarter.buildlogic.lib
import com.example.agenticstarter.buildlogic.libs
import com.example.agenticstarter.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidRoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("androidx-room3"))
        pluginManager.apply(libs.pluginId("ksp"))
        extensions.configure<RoomExtension> { schemaDirectory("$projectDir/schemas") }
        dependencies {
            "implementation"(libs.lib("androidx-room3-runtime"))
            "ksp"(libs.lib("androidx-room3-compiler"))
        }
    }
}
