plugins {
    alias(libs.plugins.agentic.android.library)
    alias(libs.plugins.agentic.hilt)
}

android {
    namespace = "com.example.agenticstarter.core.data"
}

dependencies {
    api(projects.core.domain)
    implementation(projects.core.database)
    implementation(projects.core.datastore)
    implementation(projects.core.network)
    // CoreErrorMapper recognises Retrofit's HttpException.
    implementation(libs.retrofit)
    implementation(libs.timber)

    testImplementation(libs.robolectric)
}
