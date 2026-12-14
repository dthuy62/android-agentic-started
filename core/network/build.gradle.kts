plugins {
    alias(libs.plugins.agentic.android.library)
    alias(libs.plugins.agentic.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.example.agenticstarter.core.network"
    defaultConfig {
        // Empty means no backend: the app syncs to an in-memory fake (see di/NetworkModule.kt).
        val backendUrl = providers.gradleProperty("backendUrl").orElse("").get()
        buildConfigField("String", "BACKEND_URL", "\"$backendUrl\"")
    }
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp.logging.interceptor)
}
