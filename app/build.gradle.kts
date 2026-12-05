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
        versionCode = 9
        versionName = "0.2.7"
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
    // Keep Android platform APIs only for device compatibility.
}