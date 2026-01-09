plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.devtools.ksp)
    // The Safe Args plugin must be declared in the root build.gradle or settings.gradle
    // Applying it here without a version is correct if it's declared elsewhere.
    id("androidx.navigation.safeargs.kotlin")
    id("com.google.dagger.hilt.android") version "2.51.1" apply true
    id("kotlin-parcelize")
}

android {
    namespace = "com.james.telugubible"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.james.telugubible"
        minSdk = 26
        targetSdk = 35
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
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    // Standard dependencies
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)

    // ================== THE FINAL, ESSENTIAL FIX START ==================
    // Your versions for lifecycle and navigation are incompatible with Hilt.
    // We are updating all of them to a known stable and compatible set.

    // Lifecycle components (ViewModel, LiveData)
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")

    // Navigation components
    implementation("androidx.navigation:navigation-fragment-ktx:2.7.7")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.7")
    // =================== THE FINAL, ESSENTIAL FIX END ===================

    // Core, Room, and Hilt dependencies
    implementation(libs.room.runtime)
    implementation(libs.core.ktx) // Use the KTX version
    ksp(libs.room.compiler)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.fragment)
    implementation(libs.room.ktx)
    annotationProcessor(libs.room.compiler)
// ================== NETWORKING LIBRARIES START ==================
    // Retrofit for making network calls
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    // Moshi for parsing JSON data from the API
    implementation("com.squareup.retrofit2:converter-moshi:2.9.0")
    implementation("com.squareup.moshi:moshi-kotlin:1.15.0")
    // OkHttp's logging interceptor to see API requests/responses in Logcat (very useful for debugging)
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    // =================== NETWORKING LIBRARIES END ===================

    // Test dependencies
    testImplementation(libs.junit)
    testImplementation("org.mockito:mockito-core:5.11.0")
    testImplementation("org.mockito.kotlin:mockito-kotlin:5.3.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.0")
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}

