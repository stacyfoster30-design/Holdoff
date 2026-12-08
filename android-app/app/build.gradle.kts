plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp") version "1.9.20-1.0.14"
}

// Fix duplicate annotations classpath conflict (SQLCipher/Room integration)
configurations {
    all {
        exclude(group = "com.intellij", module = "annotations")
    }
}

// Redirect build output to app/build/ so the CI workflow can find artifacts
// at the expected path: app/build/outputs/...
layout.buildDirectory.set(rootProject.layout.projectDirectory.dir("app/build"))

android {
    namespace = "com.holdoff.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.holdoff.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 8
        versionName = "1.2.0"
        vectorDrawables { useSupportLibrary = true }
    }

    signingConfigs {
        create("release") {
            val keystorePath = System.getenv("CM_KEYSTORE_PATH") ?: System.getenv("HOLDOFF_KEYSTORE_PATH")
            storeFile = if (keystorePath != null) file(keystorePath) else null
            storePassword = System.getenv("CM_KEYSTORE_PASSWORD") ?: System.getenv("HOLDOFF_KEYSTORE_PASSWORD") ?: ""
            keyAlias = System.getenv("CM_KEY_ALIAS") ?: System.getenv("HOLDOFF_KEY_ALIAS") ?: ""
            keyPassword = System.getenv("CM_KEY_PASSWORD") ?: System.getenv("HOLDOFF_KEY_PASSWORD") ?: ""
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
            "-opt-in=androidx.compose.animation.ExperimentalAnimationApi"
        )
    }

    buildFeatures { compose = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.3" }

    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.02.00")
    implementation(composeBom)

    // Core
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")

    // Compose
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.7.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // Networking — OkHttp (used by HoldOffApi for auth + companion chat)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Google Sign-In + Play Billing + Custom Tabs
    implementation("com.google.android.gms:play-services-auth:21.0.0")
    implementation("com.android.billingclient:billing-ktx:6.1.0")
    implementation("androidx.browser:browser:1.7.0")

    // Images, preferences, local DB
    implementation("io.coil-kt:coil-compose:2.5.0")
    implementation("androidx.datastore:datastore-preferences:1.0.0")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    implementation("net.zetetic:android-database-sqlcipher:4.5.4")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
