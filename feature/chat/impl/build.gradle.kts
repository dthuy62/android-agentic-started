plugins {
    alias(libs.plugins.agentic.android.feature.impl)
}

android {
    namespace = "com.example.agenticstarter.feature.chat.impl"
}

dependencies {
    implementation(projects.feature.chat.api)
    implementation(projects.feature.settings.api)
    implementation(libs.androidx.compose.material.icons.core)
}
