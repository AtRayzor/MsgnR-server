plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.dev.timray.messager.gradle.buildtypes)
}

android {
    namespace = "dev.timray.messager.navigation"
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
}

dependencies {
    implementation(projects.utils)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
