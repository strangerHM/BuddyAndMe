plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services") }

android {
    namespace = "com.example.buddyandme"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.buddyandme"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation(libs.recyclerview)
    implementation(libs.drawerlayout)
    implementation(libs.viewpager2)
    // Firebase version management
    implementation(platform("com.google.firebase:firebase-bom:35.3.0"))
    implementation("com.google.android.gms:play-services-location:21.4.0")

// Firebase Realtime Database
    implementation("com.google.firebase:firebase-database")
}