plugins {
    alias(libs.plugins.agentic.android.library)
}

android {
    namespace = "com.example.agenticstarter.core.navigation"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
}
