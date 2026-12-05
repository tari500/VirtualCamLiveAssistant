plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.virtualcamlive.assistant"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.virtualcamlive.assistant"
        minSdk = 24
        targetSdk = 35
        versionCode = 5
        versionName = "0.2.3"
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
    // Compatibility baseline: Android platform APIs only.
}