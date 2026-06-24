plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.jetbrains.kotlin.serialization) // serialization for type safe navigation
    alias(libs.plugins.hilt)             // dagger
    kotlin("kapt")                      // annotation processing
}

android {
    namespace = "com.example.filedownloadlibrary"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.filedownloadlibrary"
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
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation(libs.androidx.navigation.compose)  // compose navigation
    implementation(libs.androidx.hilt.navigation.compose)     // use hilt in compose
    implementation(libs.kotlinx.serialization.json)   // serialization for type safe navigation
    implementation(libs.coil)                         // coil for image loading
    implementation(libs.viewModel.compose)            // viewmodel in compose
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.room.runtime)            // room db
    implementation(libs.room.ktx)
    kapt(libs.room.compiler)
    implementation(libs.dagger.hilt.android)           // dagger hilt
    kapt(libs.dagger.hilt.compiler)                    // hilt annotation processing
    implementation(libs.paging.runtime)                // paging
    implementation(libs.paging.compose)
    implementation(libs.room.paging)
    implementation(libs.lottie.compose)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
    implementation(libs.okhttp)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test) // implementation only added for testing , other modules will not use this dependency
    api(libs.retrofit)                               // using api this dependency is exposed to other modules as well
    api(libs.converter.gson)

    implementation(libs.work.manager)
    implementation(libs.work.manager.dagger)
    kapt(libs.work.manager.dagger.kapt)
}