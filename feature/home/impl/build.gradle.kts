plugins {
    alias(libs.plugins.agentic.android.feature.impl)
}

android {
    namespace = "com.example.agenticstarter.feature.home.impl"
}

dependencies {
    implementation(projects.feature.home.api)
}
