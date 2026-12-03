plugins {
    alias(libs.plugins.android.application)
}

val openWeatherApiKey = rootProject.file(".env").takeIf{ it.exists() }
    ?.readLines()
    ?.firstOrNull {
        it.trim().startsWith("OPENWEATHER_API_KEY ")
    }
    ?.substringAfter("OPENWEATHER_API_KEY ")
    ?.trim()
    .orEmpty()

android {
    namespace = "com.simpleMap.hubertN"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.simpleMap.hubertN"
        minSdk = 28
        targetSdk = 37
        versionCode = 1
        versionName = "0.3.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "OPENWEATHER_API_KEY", "\"$openWeatherApiKey\"")
    }
    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.room.common)
    implementation(libs.room.runtime)
    implementation(libs.swiperefreshlayout)
    implementation(libs.osmdroid.android)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    annotationProcessor(libs.room.compiler)
}