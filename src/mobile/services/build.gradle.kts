import dev.zacsweers.metro.gradle.DelicateMetroGradleApi

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.dev.zacsweers.metro)
    alias(libs.plugins.io.kotest)
    alias(libs.plugins.dev.timray.messager.gradle.buildtypes)
}

android {
    namespace = "dev.timray.messager.services"
    compileSdk {
        version =
            release(37) {
                minorApiLevel = 1
            }
    }

    defaultConfig {
        minSdk = 35

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    testOptions {
        unitTests {
            all { test -> test.useJUnitPlatform() }
        }
    }
}

metro {
    debug.set(true)
    @OptIn(DelicateMetroGradleApi::class)
    reportsDestination.set(layout.buildDirectory.dir("metro/reports"))
    generateContributionProviders.set(true)
}

dependencies {
    implementation(kotlin("reflect"))
    implementation(libs.material)
    implementation(projects.statetree)
    implementation(projects.core)
    implementation(projects.di)
    implementation(projects.utils)
    implementation(libs.metrox.android)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.java.jwt)
    implementation(libs.kotlinx.datetime)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.kotest.runner.junit5)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
