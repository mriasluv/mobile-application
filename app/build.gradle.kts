plugins {
    id("com.android.application")
    // Aktifkan baris di bawah selepas anda masukkan fail google-services.json ke folder app/
    // id("com.google.gms.google-services")
}

android {
    namespace = "com.uthm.tasktrack"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.uthm.tasktrack"
        minSdk = 29 // Android 10.0+ mengikut skop projek
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // Firebase BoM & Realtime Database / Auth
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-database")
    implementation("com.google.firebase:firebase-auth")
}