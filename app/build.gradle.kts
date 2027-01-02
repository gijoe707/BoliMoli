import com.github.triplet.gradle.androidpublisher.ReleaseStatus

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    id("com.github.triplet.play") version "4.1.2"
}

// -PspeechTest builds a separate app that keeps what the offline speech model hears, to judge it on real voices
val speechTest = project.hasProperty("speechTest")

// -PsideBySide installs next to the app from Play, so a phone can be tried without losing its saved progress
val sideBySide = project.hasProperty("sideBySide")

// -PunlockPlus opens every Plus feature without a purchase, to try them on a phone. Never for Play.
val unlockPlus = project.hasProperty("unlockPlus")

// The upload key's passwords and the Play key file are set in ~/.gradle/gradle.properties, never in the repository
val storePass = providers.gradleProperty("BOLIMOLI_STORE_PASSWORD").orNull?.takeIf { it.isNotBlank() }

android {
    namespace = "com.openpaperlabs.bolimoli"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.openpaperlabs.bolimoli"
        minSdk = 33
        targetSdk = 37
        // Add 1 for every bundle uploaded to any Play track, even one that is never released; Play rejects a reused
        // number. versionName is what people read: raise the last part for fixes, the middle part for new features.
        versionCode = 5
        versionName = "1.0.2"

        if (speechTest) applicationIdSuffix = ".offline"
        if (sideBySide) applicationIdSuffix = ".dev"
        manifestPlaceholders["appLabel"] = when {
            speechTest -> "BoliMoli offline test"
            sideBySide -> "BoliMoli dev"
            else -> "@string/app_name"
        }
        buildConfigField("boolean", "SAVE_SPEECH", speechTest.toString())
        buildConfigField("boolean", "UNLOCK_PLUS", unlockPlus.toString())

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // One on-demand pack per language in speech-packs/ and per text recognition model in ocr-packs/ (filled by
    // tools/fetch-speech.sh and tools/fetch-ocr.sh, not in the repository)
    assetPacks += listOf("speech-packs", "ocr-packs").flatMap { folder ->
        rootDir.resolve(folder).listFiles().orEmpty().filter { it.isDirectory }.map { ":${it.name}" }
    }

    // The parent picks the interface language inside the app, so every phone needs all of them. By default Play
    // installs only the phone's own languages, and the app cannot fetch the rest (no INTERNET permission).
    bundle {
        language {
            enableSplit = false
        }
    }

    // Android calls that only write the log do nothing in unit tests
    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // Without the passwords a release is signed with the debug key, which Play rejects
    signingConfigs {
        if (storePass != null) create("upload") {
            storeFile = providers.gradleProperty("BOLIMOLI_STORE_FILE").orNull?.let(::file)
                ?: rootDir.resolveSibling("KeyStore/jks")
            storePassword = storePass
            keyAlias = "key0"
            keyPassword = providers.gradleProperty("BOLIMOLI_KEY_PASSWORD").orNull
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName(if (storePass != null) "upload" else "debug")
            // Shrink and optimise; what must stay is listed in src/main/keepRules
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

// ./gradlew publishReleaseBundle leaves a draft on internal testing; releasing it is done in Play Console
play {
    providers.gradleProperty("PLAY_KEY_FILE").orNull?.let { serviceAccountCredentials.set(file(it)) }
    track.set("internal")
    releaseStatus.set(ReleaseStatus.DRAFT)
}

dependencies {
    // Not in the repository: run tools/fetch-speech.sh once
    implementation(files("libs/sherpa-onnx-2.0.4.aar"))
    implementation("com.google.android.play:asset-delivery:2.3.0")
    implementation("com.android.billingclient:billing:9.2.1")
    // Reads the words in a photographed page on the phone; its models are on-demand packs
    implementation("cz.adaptech.tesseract4android:tesseract4android:4.9.0")

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    
    implementation(platform(libs.androidx.compose.bom))
    // Android has org.json built in; unit tests run on the desktop and need the library
    testImplementation("org.json:json:20240303")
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

// A release without every speech pack would leave languages with nothing to download
// The languages come from the same list the app reads
val speechLanguages = (groovy.json.JsonSlurper()
    .parse(file("src/main/assets/curriculum/index.json")) as Map<*, *>)["languages"] as List<*>
val checkSpeechPacks by tasks.registering {
    val folder = rootDir.resolve("speech-packs")
    val languages = speechLanguages
    doLast {
        val missing = languages.filterNot {
            folder.resolve("speech_$it/src/main/assets/indic/$it/model.int8.onnx").isFile &&
                folder.resolve("speech_$it/src/main/assets/indic/$it/tokens.txt").isFile
        }
        check(missing.isEmpty()) { "Speech packs missing: $missing. Run: sh tools/fetch-speech.sh all" }
    }
}
tasks.matching { it.name == "bundleRelease" || it.name == "assembleRelease" }.configureEach { dependsOn(checkSpeechPacks) }

// A bundle is what goes to Play, and it must never give Plus away
tasks.matching { it.name == "bundleRelease" }.configureEach {
    val unlocked = unlockPlus
    doFirst { check(!unlocked) { "Do not build a bundle with -PunlockPlus" } }
}

// Without the models a photo could not be read
val checkOcrModels by tasks.registering {
    val list = rootDir.resolve("tools/ocr-models.sha256")
    val folder = rootDir.resolve("ocr-packs")
    doLast {
        val missing = list.readLines().map { it.substringAfterLast(' ').removePrefix("*").removeSuffix(".traineddata") }
            .filterNot { folder.resolve("ocr_$it/src/main/assets/tessdata/$it.traineddata").isFile }
        check(missing.isEmpty()) { "Text recognition models missing: $missing. Run: sh tools/fetch-ocr.sh" }
    }
}
tasks.matching { it.name == "bundleRelease" || it.name == "assembleRelease" }.configureEach { dependsOn(checkOcrModels) }
