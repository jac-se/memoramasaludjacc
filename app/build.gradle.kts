import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Identificadores reales de AdMob: ponerlos en gradle.properties para publicar con anuncios.
val admobAppId = providers.gradleProperty("admobAppId").orNull.orEmpty()
val admobInterstitialId = providers.gradleProperty("admobInterstitialId").orNull.orEmpty()
val releaseAds = admobAppId.isNotBlank() && admobInterstitialId.isNotBlank()

android {
    namespace = "cisneros.memoramasaludjacc"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "cisneros.memoramasaludjacc"
        minSdk = 29
        targetSdk = 36
        versionCode = 10
        versionName = "1.0.10"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // identificadores de PRUEBA publicados por Google
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
            buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"ca-app-pub-3940256099942544/1033173712\"")
        }
        release {
            manifestPlaceholders["admobAppId"] = admobAppId
            buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"$admobInterstitialId\"")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    sourceSets {
        getByName("debug") {
            java.srcDir("src/ads/java")
            manifest.srcFile("src/ads/AndroidManifest.xml")
        }
        getByName("release") {
            java.srcDir(if (releaseAds) "src/ads/java" else "src/noads/java")
            if (releaseAds) manifest.srcFile("src/ads/AndroidManifest.xml")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.play.services.games.v2)
    implementation("com.google.android.play:review:2.0.2")
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.androidx.fragment.ktx)
    // Anuncios: siempre en debug (de prueba); en release solo con identificadores reales
    debugImplementation(libs.play.services.ads)
    debugImplementation(libs.user.messaging.platform)
    if (releaseAds) {
        releaseImplementation(libs.play.services.ads)
        releaseImplementation(libs.user.messaging.platform)
    }
}
