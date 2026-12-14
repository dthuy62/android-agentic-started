plugins {
    alias(libs.plugins.agentic.android.library)
}

android {
    namespace = "com.example.agenticstarter.core.testing"
}

// Fakes, coroutine rules and the Hilt test runner shared by every module's tests.
dependencies {
    api(projects.core.domain)
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
    api(libs.androidx.test.runner)
    api(libs.hilt.android.testing)
}
