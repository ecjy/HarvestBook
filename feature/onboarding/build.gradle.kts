plugins {
    alias(libs.plugins.androidLibrary)
}

android {
    namespace = "com.example.harvestbook.feature.onboarding"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
