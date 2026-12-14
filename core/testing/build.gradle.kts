plugins {
    alias(libs.plugins.agentic.jvm.library)
}

// Fakes and coroutine rules shared by every module's tests. Pure Kotlin, so JVM modules can use it too.
dependencies {
    api(projects.core.domain)
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
