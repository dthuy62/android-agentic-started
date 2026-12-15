plugins {
    alias(libs.plugins.agentic.android.library.compose)
}

android {
    namespace = "com.example.agenticstarter.core.ui"
}

dependencies {
    api(projects.core.common)
    api(projects.core.navigation)
    api(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.compose.ui)
}
