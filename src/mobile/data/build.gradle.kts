import com.android.build.gradle.internal.tasks.factory.dependsOn

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.io.kotest)
    alias(libs.plugins.app.cash.sqldelight)
    alias(libs.plugins.dev.zacsweers.metro)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.dev.timray.messager.gradle.buildtypes)
}

android {
    namespace = "dev.timray.messager.data"
    compileSdk {
        version =
            release(37) {
                minorApiLevel = 1
            }
    }

    testOptions {
        unitTests.all { test ->
            test.useJUnitPlatform()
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

metro {
    generateContributionProviders.set(true)
}

sqldelight {
    databases {
        register("Database") {
            packageName.set("dev.timray.messager.data.local.db")
            srcDirs.setFrom("src/main/sqldelight")
            schemaOutputDirectory.set(file("src/main/sqldelight/databases"))
            generateAsync.set(true)
            verifyMigrations.set(true)
        }
    }
}

tasks.build.dependsOn(tasks.verifySqlDelightMigration)

/*tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}*/

dependencies {
    implementation(projects.core)
    implementation(projects.utils)
    implementation(projects.di)
    implementation(projects.statetree)
    implementation(project(":services"))
    implementation(projects.services)
    implementation(libs.java.jwt)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.ktor.client.auth)
    implementation(libs.ktor.client.logging)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.androidx.datastore.tink)
    implementation(libs.dev.timray.srk)
    implementation(kotlin("reflect"))
    // implementation(libs.signalrkore)
    // implementation(libs.microsoft.signalr)
    implementation(libs.kotlinx.datetime)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.rx3)
    implementation(libs.app.cash.sqldelight.android.driver)
    implementation(libs.app.cash.sqldelight.coroutines.extensions)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    testImplementation(libs.kotest.runner.junit5)
    testImplementation(libs.kotest.assertions.core)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
