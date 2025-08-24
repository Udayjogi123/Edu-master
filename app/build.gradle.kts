plugins {
    id("com.google.gms.google-services")
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.edumaster"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.edumaster"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // In the android { ... } block
            buildFeatures {
                viewBinding = true
            }
        }
    }
    // In the android { ... } block

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
// In the android { ... } block

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.database)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation(platform("com.google.firebase:firebase-bom:34.1.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-auth")
    // Use the latest version of play-services-auth
    implementation("com.google.android.gms:play-services-auth:21.2.0")
    implementation("com.google.android.material:material:1.5.0")
    implementation("com.airbnb.android:lottie:6.0.0")
        implementation ("io.github.jan-tenner.supabase-kotlin:supabase-kotlin-auth:0.10.1")
        implementation ("io.github.jan-tenner.supabase-kotlin:supabase-kotlin-postgrest:0.10.1")
        implementation ("io.github.jan-tenner.supabase-kotlin:supabase-kotlin-realtime:0.10.1")
        implementation ("io.github.jan-tenner.supabase-kotlin:supabase-kotlin-storage:0.10.1")
    // implementation("com.google.android.gms:play-services-auth:20.7.0") // Remove this line
    // implementation("com.google.android.material:material:1.12.0") // Already included via libs.material
    // implementation("androidx.constraintlayout:constraintlayout:2.1.4") // Already included via libs.constraintlayout
    // implementation ("androidx.activity:activity:1.6.0-alpha05") // Already included via libs.activity and newer
}
