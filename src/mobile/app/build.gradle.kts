import dev.timray.messager.gradle.buildtypes.staging
import dev.timray.messager.gradle.network.BackendEnvironments
import dev.timray.messager.gradle.network.configureBaseUrls
import dev.zacsweers.metro.gradle.DelicateMetroGradleApi
import dev.zacsweers.metro.gradle.ExperimentalMetroGradleApi
import dev.zacsweers.metro.gradle.RequiresIdeSupport
import java.io.FileInputStream
import java.util.Properties
import kotlin.apply

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.dev.zacsweers.metro)
    // alias(libs.plugins.ksp)
    alias(libs.plugins.io.kotest)
    alias(libs.plugins.dev.timray.messager.gradle.network)
    alias(libs.plugins.dev.timray.messager.gradle.buildtypes)
}

android {
    namespace = "dev.timray.messager"
    compileSdk {
        version =
            release(37) {
                minorApiLevel = 1
            }
    }

    defaultConfig {
        applicationId = "dev.timray.messager"
        minSdk = 35
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("staging") {
            val keystorePropertiesFile = rootProject.file("keystore.staging.properties")
            val keystoreProperties =
                Properties().apply {
                    load(FileInputStream(keystorePropertiesFile))
                }

            storeFile = file("$rootDir/staging.jks")
            storePassword = keystoreProperties["storePassword"] as String
            keyAlias = keystoreProperties["keyAlias"] as String
            keyPassword = keystoreProperties["storePassword"] as String
        }
    }

    buildTypes {
        debug {
            configureBaseUrls(BackendEnvironments.debug)
            manifestPlaceholders["usesCleartextTraffic"] = true
        }

        staging {

            configureBaseUrls(BackendEnvironments.staging)
            manifestPlaceholders["usesCleartextTraffic"] = false
            signingConfig = signingConfigs.getByName("staging")
            isDebuggable = true
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }

        release {
            manifestPlaceholders["usesCleartextTraffic"] = false
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

@OptIn(DelicateMetroGradleApi::class, RequiresIdeSupport::class)
metro {
    reportsDestination.set(layout.buildDirectory.dir("reports/metro"))
    generateAssistedFactories.set(true)
    generateContributionProviders.set(true)
    debug.set(true)

    @OptIn(ExperimentalMetroGradleApi::class)
    hiddenDependencies {
        checkOnCompile.set(true)
    }
}

dependencies {
    implementation(projects.colorUtilities)
    implementation(projects.core)
    implementation(projects.utils)
    implementation(projects.di)
    implementation(project(":data"))
    implementation(project(":services"))
    implementation(projects.navigation)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.slf4j.api)
    implementation(libs.slf4j.android)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.coil.compose)
    runtimeOnly(libs.coil.network.ktor3.android)
    implementation(libs.androidx.compose.ui.text.google.fonts)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive.navigation3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.metrox.android)
    implementation(libs.metrox.viewmodel.compose)
    implementation(libs.kotlinx.datetime)
    testImplementation(libs.junit)
    testImplementation(libs.kotest.runner.junit5)
    androidTestImplementation(libs.kotest.runner.junit5)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
