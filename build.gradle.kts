plugins {
    id("com.android.application") version "35.0.1" apply true
    id("org.jetbrains.kotlin.android") version "1.9.23" apply true
    id("com.android.library") version "35.0.1" apply false
    id("androidx.navigation.safeargs.kotlin") "2.8.0" apply true
}

android {
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.pawweather"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures {
        compose true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.7.2"
    }
    packagingOptions {
        resources {
            excludes += "/META-INF/{LICENSE,NOTICE}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.0")
    implementation("androidx.activity:activity-ktx:1.8.2")
    implementation("androidx.compose.material3:material3:1.3.0")
    implementation("androidx.compose.ui:ui:1.5.0")
    implementation("androidx.compose.ui:ui-graphics:1.5.0")
    implementation("androidx.compose.material:material-icons-core:1.12.0")
    implementation("androidx.compose.material:material-icons-extended:1.12.0")
    // Coroutines for Android
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    // Location
    implementation("com.google.android.gms:play-services-location:21.1.1")
    // OkHttp for HTTP (more robust than HttpURLConnection)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}