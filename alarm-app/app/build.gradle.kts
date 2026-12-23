plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.amrit.jaago"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.amrit.jaago"
        minSdk = 26
        targetSdk = 34
        // Rises with every CI build, so Android always treats a new APK as an update.
        val runNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 0
        versionCode = 100 + runNumber
        versionName = "2.0.$runNumber"
        vectorDrawables { useSupportLibrary = true }
    }

    // One permanent key for every build. Without it each CI machine invents a
    // random debug key, and Android refuses to install an update signed by a
    // different key ("App not installed"). The repo is public, so this key is
    // public too: only ever install Jaago APKs built from this repository.
    signingConfigs {
        create("jaago") {
            storeFile = file("jaago.keystore")
            storeType = "pkcs12"
            storePassword = "jaago-public-key"
            keyAlias = "jaago"
            keyPassword = "jaago-public-key"
            enableV1Signing = true
            enableV2Signing = true
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("jaago")
        }
        // The one that is handed over. Compose stutters in a debug build, and without
        // the unused parts of the libraries the file is much smaller.
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("jaago")
            // Phones have one of these two; the others are for emulators and old tablets.
            ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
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
        freeCompilerArgs = freeCompilerArgs + listOf(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
            "-opt-in=androidx.compose.ui.ExperimentalComposeUiApi",
            "-opt-in=androidx.camera.core.ExperimentalGetImage"
        )
    }

    buildFeatures {
        compose = true
    }

    // The networks are read straight out of the installed app, which needs them uncompressed.
    androidResources {
        noCompress += "tflite"
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.maxHeapSize = "2g"
                it.maxParallelForks = 3
                // Screens of one class must not wait for what another class left behind.
                it.setForkEvery(1L)
                it.systemProperty("robolectric.dependency.repo.id", "google-copy")
                it.systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2")
                // Where the photographs of the screens go.
                it.systemProperty("arise.shots", layout.buildDirectory.dir("shots").get().asFile.path)
                it.testLogging { exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
            }
        }
    }

    packaging {
        resources {
            excludes.add("/META-INF/{AL2.0,LGPL2.1}")
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    implementation(platform("androidx.compose:compose-bom:2024.01.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    // Camera preview + offline barcode/QR recognition
    val cameraX = "1.3.1"
    implementation("androidx.camera:camera-core:$cameraX")
    implementation("androidx.camera:camera-camera2:$cameraX")
    implementation("androidx.camera:camera-lifecycle:$cameraX")
    implementation("androidx.camera:camera-view:$cameraX")
    implementation("com.google.mlkit:barcode-scanning:17.2.0")

    // Runs the two small networks that know things and places, on the phone itself
    implementation("org.tensorflow:tensorflow-lite:2.16.1")

    testImplementation(platform("androidx.compose:compose-bom:2024.01.00"))
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core-ktx:1.5.0")
    testImplementation("androidx.test.ext:junit-ktx:1.1.5")
    testImplementation("androidx.compose.ui:ui-test-junit4")
}
