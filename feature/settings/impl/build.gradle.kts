plugins {
    alias(libs.plugins.agentic.android.feature.impl)
}

android {
    namespace = "com.example.agenticstarter.feature.settings.impl"
}

dependencies {
    implementation(projects.feature.settings.api)
    implementation(libs.androidx.compose.material.icons.core)
}
