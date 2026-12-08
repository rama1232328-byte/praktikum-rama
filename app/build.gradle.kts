plugins {
    id("com.android.application")
}

android {
    namespace = "com.praktikum.consumingwebservices"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.praktikum.consumingwebservices"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation("com.android.volley:volley:1.2.1")
}
