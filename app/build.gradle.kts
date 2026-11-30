plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val persistentDebugKeystore = layout.buildDirectory.file("signing/juiced-debug.keystore").get().asFile
val encodedDebugKeystore = file("debug.keystore.base64").readText().trim()
persistentDebugKeystore.parentFile.mkdirs()
persistentDebugKeystore.writeBytes(java.util.Base64.getDecoder().decode(encodedDebugKeystore))

android {
    namespace = "com.vinithreddybanda.juiced"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.vinithreddybanda.juiced"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "0.2.1"
    }

    signingConfigs {
        getByName("debug") {
            storeFile = persistentDebugKeystore
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.10.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
