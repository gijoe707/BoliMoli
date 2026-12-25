plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.openpaperlabs.bolimoli"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.openpaperlabs.bolimoli"
        minSdk = 33
        targetSdk = 37
        versionCode = 2
        versionName = "1.0.1"

        // -PspeechTest builds a separate app that keeps the recordings of the offline word check, with their scores
        val speechTest = project.hasProperty("speechTest")
        if (speechTest) applicationIdSuffix = ".offline"
        manifestPlaceholders["appLabel"] = if (speechTest) "BoliMoli offline test" else "@string/app_name"
        buildConfigField("boolean", "SAVE_SPEECH", speechTest.toString())

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("debug")
            // Standard release configuration
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    
    implementation(platform(libs.androidx.compose.bom))
    implementation("org.json:json:20240303")
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    debugImplementation(libs.androidx.ui.tooling)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}