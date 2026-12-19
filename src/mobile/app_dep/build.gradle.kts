import java.io.FileInputStream
import java.util.Properties

apply(from = "config.gradle.kts")

fun com.android.build.api.dsl.VariantDimension.addUrlBuildConfigFields(buildType: String) {
    val urlConfigMap: Map<String, Map<String, String>> by project.extra
    val urlConfig =
        urlConfigMap[buildType] ?: error("Configuration not found for buildType '$buildType'.")

    if (urlConfig.isEmpty()) error("No URL configurations were found.")

    urlConfig.forEach { (name, value) ->
        buildConfigField("String", name, value)
    }
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.io.kotest)
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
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

        addUrlBuildConfigFields("debug")
    }

    buildFeatures {
        resValues = true
        buildConfig = true
    }

    signingConfigs {
        create("dev_testing") {
            val keystorePropertiesFile = rootProject.file("keystore.dev_testing.properties")
            val keystoreProperties =
                Properties().apply {
                    load(FileInputStream(keystorePropertiesFile))
                }

            storeFile = file("$rootDir/dev_testing.jks")
            storePassword = keystoreProperties["storePassword"] as String
            keyAlias = keystoreProperties["keyAlias"] as String
            keyPassword = keystoreProperties["keyPassword"] as String
        }
    }

    buildTypes {
        debug {
            addUrlBuildConfigFields("debug")
        }

        create("dev_testing") {
            isDebuggable = true
            addUrlBuildConfigFields("dev_testing")
            signingConfig = signingConfigs.getByName("dev_testing")
        }

        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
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

dependencies {
    implementation(projects.navigation)
    implementation(projects.core)
    implementation(projects.utils)
    implementation(projects.services)
    api(kotlin("reflect"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.ui.text.google.fonts)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive.navigation3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.constraintslayout)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.hilt.work)
    implementation(libs.hilt)
    implementation(libs.okhttp3.okhttp)
    implementation(libs.okhttp3.loggging.interceptor)
    implementation(libs.launchdarkly.okhttp.eventsource)
    implementation(libs.gson)
    implementation(libs.androidx.lifecycle.viewmodel.savedstate)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.androidx.androidx.room.gradle.plugin)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.runtime)
    ksp(libs.hilt.compiler)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.kotlinx.datetime)
    implementation(projects.colorUtilities)
    implementation(platform(libs.firebase.bom))
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotest.runner.junit5)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
