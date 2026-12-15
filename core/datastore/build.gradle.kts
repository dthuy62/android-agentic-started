plugins {
    alias(libs.plugins.agentic.android.library)
    alias(libs.plugins.agentic.hilt)
}

android {
    namespace = "com.example.agenticstarter.core.datastore"
}

dependencies {
    api(libs.androidx.datastore.preferences)
}
