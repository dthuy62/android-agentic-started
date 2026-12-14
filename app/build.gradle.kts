plugins {
    alias(libs.plugins.agentic.android.application)
    alias(libs.plugins.agentic.hilt)
    alias(libs.plugins.agentic.android.room)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "com.example.agenticstarter"

    defaultConfig {
        applicationId = "com.example.agenticstarter"
        testInstrumentationRunner = "com.example.agenticstarter.HiltTestRunner"
        versionCode = providers.gradleProperty("versionCode").map(String::toInt).orElse(1).get()
        versionName = "0.1.0"
        // Empty means no backend: the app syncs to an in-memory fake (see di/NetworkModule.kt).
        val backendUrl = providers.gradleProperty("backendUrl").orElse("").get()
        buildConfigField("String", "BACKEND_URL", "\"$backendUrl\"")
    }

    // Signing values only come from the environment (CI or a developer shell); without them release stays unsigned.
    val keystorePath = providers.environmentVariable("ANDROID_KEYSTORE_FILE").orNull
    signingConfigs {
        if (keystorePath != null) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = providers.environmentVariable("ANDROID_KEYSTORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("ANDROID_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("ANDROID_KEY_PASSWORD").get()
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfigs.findByName("release")?.let { signingConfig = it }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    buildFeatures {
        buildConfig = true
    }
}

// DocsTest reads these files, so editing them must rerun the unit tests instead of reusing an up-to-date result.
tasks.withType<Test>().configureEach {
    inputs.files(
        rootProject.fileTree("docs"),
        rootProject.fileTree(".claude/skills"),
        rootProject.files("README.md", "AGENTS.md"),
    ).withPropertyName("docsInputs").withPathSensitivity(PathSensitivity.RELATIVE)
}

roborazzi {
    // Baselines are committed next to the tests; `recordRoborazziDebug` rewrites them, `verifyRoborazziDebug` checks.
    outputDir.set(file("src/test/screenshots"))
}

dependencies {
    implementation(projects.core.domain)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.collections.immutable)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.hilt.navigation.compose)

    implementation(libs.androidx.datastore.preferences)

    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp.logging.interceptor)

    implementation(libs.arrow.core)
    implementation(libs.timber)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.konsist)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.compiler)
}
