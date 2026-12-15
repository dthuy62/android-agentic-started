plugins {
    alias(libs.plugins.agentic.android.feature.impl)
}

android {
    namespace = "com.example.agenticstarter.feature.shop.impl"
}

dependencies {
    implementation(projects.feature.shop.api)
    implementation(projects.feature.payment.api)
}
