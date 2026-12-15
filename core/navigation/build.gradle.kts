plugins {
    alias(libs.plugins.agentic.android.library)
}

android {
    namespace = "com.example.agenticstarter.core.navigation"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
    api(libs.kotlinx.coroutines.core)
    implementation(libs.javax.inject)
}
