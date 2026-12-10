plugins {
    id("com.android.application")
}

android {
    namespace = "com.stillframe.app"
    compileSdk = 36

    defaultConfig {
        // A fresh package ID avoids collisions with earlier experimental APKs.
        applicationId = "com.stillframe.mobile"
        minSdk = 23
        targetSdk = 36
        versionCode = 2
        versionName = "1.0.1"
    }

    buildTypes {
        release {
            // This is a sideloadable test build, not a Play Store release.
            // Keep code un-obfuscated so installation/runtime issues are easier to diagnose.
            isMinifyEnabled = false
            // GitHub Actions has no persistent release key configured yet.
            // Use the CI debug key for this one-off installable test artifact.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
