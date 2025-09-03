plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")  // KAPT plugin for annotation processing
}

android {
    namespace = "com.example.healthapp"  // Specify your app's namespace here

    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.healthapp"
        minSdk = 24
        targetSdk = 34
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

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    // Retrofit for network calls
    implementation("com.squareup.retrofit2:retrofit:2.11.0")  // Retrofit core library
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")  // Gson converter for Retrofit
    implementation("com.squareup.okhttp3:okhttp:4.12.0")  // OkHttp for making network requests

    // Jetpack Compose dependencies
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))  // Compose BOM for version compatibility
    implementation("androidx.compose.ui:ui")  // Core Compose UI
    implementation("androidx.compose.material3:material3")  // Material design components for Compose
    implementation("androidx.compose.ui:ui-tooling-preview")  // Tooling for previewing Compose UI
    debugImplementation("androidx.compose.ui:ui-tooling")  // Debugging support for Compose

    implementation("androidx.activity:activity-compose:1.9.2")  // Compose support for activities
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")  // Lifecycle support

    // Room Database dependencies
    implementation("androidx.room:room-runtime:2.5.1")
    kapt("androidx.room:room-compiler:2.5.1")
    implementation("androidx.room:room-ktx:2.5.1")
}
