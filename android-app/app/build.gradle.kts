plugins {
    id("com.android.application")
}

android {
    namespace = "app.privacyguard"
    compileSdk = 37

    defaultConfig {
        applicationId = "app.privacyguard"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }
}
