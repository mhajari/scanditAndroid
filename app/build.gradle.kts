import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

// The Scandit license key lives in local.properties (ignored by Git), never in the code.
// Add this line to android/local.properties:  scandit.licenseKey=YOUR_KEY
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "com.mohsen.shelfwise"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mohsen.shelfwise" // the Scandit license is tied to this id
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "0.1"

        buildConfigField(
            "String",
            "SCANDIT_LICENSE_KEY",
            "\"${localProps.getProperty("scandit.licenseKey", "")}\""
        )
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity)
    implementation(libs.scandit.core)
    implementation(libs.scandit.barcode)

    testImplementation(libs.junit)
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}
