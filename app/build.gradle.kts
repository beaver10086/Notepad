plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.android.notepad"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.android.notepad"
        minSdk = 21
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
