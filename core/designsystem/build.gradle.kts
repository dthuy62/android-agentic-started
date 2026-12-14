plugins {
    alias(libs.plugins.agentic.android.library.compose)
}

android {
    namespace = "com.example.agenticstarter.core.designsystem"
}

dependencies {
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.ui)
}
