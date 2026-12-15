plugins {
    alias(libs.plugins.agentic.android.feature.impl)
}

android {
    namespace = "com.example.agenticstarter.feature.payment.impl"
}

dependencies {
    implementation(projects.feature.payment.api)
}
