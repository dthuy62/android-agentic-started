// Convention plugins: the shared Gradle setup every module applies by id (see gradlePlugin below).
plugins {
    `kotlin-dsl`
}

group = "com.example.agenticstarter.buildlogic"

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.room3.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
    compileOnly(libs.ktlint.gradlePlugin)
    compileOnly(libs.roborazzi.gradlePlugin)
}

gradlePlugin {
    plugins {
        fun add(id: Provider<PluginDependency>, implementation: String) =
            register(implementation) {
                this.id = id.get().pluginId
                implementationClass = implementation
            }
        add(libs.plugins.agentic.android.application, "AndroidApplicationConventionPlugin")
        add(libs.plugins.agentic.android.library.asProvider(), "AndroidLibraryConventionPlugin")
        add(libs.plugins.agentic.android.library.compose, "AndroidLibraryComposeConventionPlugin")
        add(libs.plugins.agentic.android.feature.api, "AndroidFeatureApiConventionPlugin")
        add(libs.plugins.agentic.android.feature.impl, "AndroidFeatureImplConventionPlugin")
        add(libs.plugins.agentic.android.room, "AndroidRoomConventionPlugin")
        add(libs.plugins.agentic.hilt, "HiltConventionPlugin")
        add(libs.plugins.agentic.jvm.library, "JvmLibraryConventionPlugin")
    }
}
