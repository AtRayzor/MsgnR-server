import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

group = "com.example.buildlogic" // Package name for the our plugins

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.android.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("networkconfig") {
            id = "dev.timray.messager.gradle.network"
            implementationClass = "dev.timray.messager.gradle.network.NetworkConventionPlugin"
        }
        register("buildtypes") {
            id = "dev.timray.messager.gradle.buildtypes"
            implementationClass = "dev.timray.messager.gradle.buildtypes.CustomBuildTypesPlugin"
        }
    }
}
