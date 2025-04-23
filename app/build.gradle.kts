import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.services)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.crashanalytics)
    alias(libs.plugins.performance)
    alias(libs.plugins.compose)
}

android {
    namespace = "com.vikasbhardwaj.medicalcalculator"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.vikasbhardwaj.medicalcalculator"
        minSdk = 24
        targetSdk = 35
        versionCode = 10206
        versionName = "1.2.6"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        val properties = Properties().apply {
            load(project.rootProject.file("local.properties").inputStream())
        }

        buildConfigField(
            "String",
            "NEWS_BASE_URL",
            properties.getProperty("NEWS_BASE_URL", "http://10.0.2.2/wordpress/wp-json/calculator/v1/").quote()
        )
    }

    buildTypes {
        release {
            isMinifyEnabled = true // Enable ProGuard for release builds

            // 🔧 Add this block for native debug symbols
            ndk {
                debugSymbolLevel = "FULL"
            }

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

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
        viewBinding = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = libs.versions.compose.get() // Fetch from BOM
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/DEPENDENCIES"
            excludes += "/META-INF/LICENSE"
            excludes += "/META-INF/NOTICE"
        }
    }

    dependenciesInfo {
        includeInApk = true
        includeInBundle = true
    }

    buildToolsVersion = "35.0.0"
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.foundation)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.room.runtime)
    implementation(libs.kotlinx.metadata.jvm)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.room.ktx)
    implementation(libs.firebase.crashlytics.ktx)
    implementation(libs.firebase.analytics.ktx)
    implementation(libs.androidx.runtime.livedata)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation(libs.gson)

    implementation(libs.accompanist.navigation.animation)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    ksp(libs.androidx.hilt.compiler)
    ksp(libs.androidx.room.compiler)
    implementation(libs.hilt.navigation.compose)

    implementation(libs.billing.ktx) // Or latest

    // Coil
    implementation(libs.coil.compose)

    // Retrofit
    implementation(libs.retrofit)
    implementation(libs.converter.moshi)
    implementation(libs.moshi.kotlin)
    implementation(libs.logging.interceptor)

    // Splash API
    implementation(libs.androidx.core.splashscreen)

    // Compose Navigation
    implementation(libs.androidx.navigation.compose)

    // Lottie
    implementation(libs.lottie.compose)

    // Paging
    implementation(libs.androidx.paging.compose)

    // Firebase Auth
    implementation(libs.firebase.auth.ktx)

    // Play Services Auth
    implementation(libs.play.services.auth)

    // Credentials
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)

    // Identity
    implementation(libs.googleid)

    // Firebase Firestore
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.performance.ktx)

    // DataStore
    implementation(libs.androidx.datastore.preferences)

    // Icons Extended
    implementation(libs.androidx.material.icons.extended.android)
    implementation(libs.mariuszgromada.mathparser.org.mxparser)
    implementation(libs.compose.markdown)

    implementation(libs.timber)
    debugImplementation(libs.leakcanary.android)
}

fun String.quote() = "\"$this\""
