plugins { id("com.android.application") }

android {
    namespace = "dev.s24fe.tune"
    compileSdk = 36
    buildToolsVersion = "36.0.0"
    defaultConfig {
        applicationId = "dev.s24fe.tune"
        minSdk = 30 // la depuración inalámbrica existe desde Android 11
        targetSdk = 36
        versionCode = 10
        versionName = "0.2.0"
    }
    buildFeatures { aidl = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
}
