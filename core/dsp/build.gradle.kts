plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
}

// Reused (verbatim, package renamed) from Echo Music `dsp-core` module
// (EchoMusicApp/Echo-Music, GPL-3.0). See docs/SOURCE_CODE_INTEGRATION.md INT-001.
// Pure-Kotlin, no Android dependency -> fully unit-testable.

android {
    namespace = "com.luna.music.dsp"
    compileSdk = 35

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
}
