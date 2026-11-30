plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.aviatorpower.eav6"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.aviatorpower.eav6"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "6.0"
    }
}
