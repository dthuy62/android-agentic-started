plugins {
    alias(libs.plugins.agentic.jvm.library)
}

dependencies {
    api(projects.core.model)
    api(projects.core.common)
    api(libs.arrow.core)
    implementation(libs.javax.inject)

    testImplementation(projects.core.testing)
}
