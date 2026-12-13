plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.sqldelight)
    alias(libs.plugins.detekt)
    alias(libs.plugins.kotlinSerialization)
}

detekt {
    config.setFrom(files("../config/detekt/detekt.yml"))
    buildUponDefaultConfig = true

    source = files(
        "src/commonMain/kotlin",
        "src/androidMain/kotlin",
        "src/jvmMain/kotlin",
        "src/jvmTest/kotlin",
    )
}

kotlin {

    androidTarget {
        compilerOptions {
            jvmTarget.set(
                org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
            )
        }
    }

    // Target JVM para pruebas
    jvm()

    sourceSets {

        commonMain.dependencies {

            // Compose Multiplatform
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.preview)

            // SQLDelight
            implementation(libs.sqldelight.runtime)

            // Ktor Client
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)

            // Coroutines
            implementation(libs.kotlinx.coroutines.core)
        }

        androidMain.dependencies {

            implementation(libs.androidx.activity.compose)
            implementation(libs.sqldelight.android.driver)

            // Motor HTTP para Android
            implementation(libs.ktor.client.okhttp)

            // Coroutines para Android
            implementation(libs.kotlinx.coroutines.android)
        }

        jvmMain.dependencies {

            implementation(libs.sqldelight.sqlite.driver)

            // Motor HTTP para JVM
            implementation(libs.ktor.client.cio)
        }

        jvmTest.dependencies {
            implementation(libs.junit)
        }
    }
}

android {

    namespace = "ec.edu.bibliosec"

    compileSdk = 36

    defaultConfig {

        applicationId = "ec.edu.bibliosec"

        minSdk = 26
        targetSdk = 35

        versionCode = 1
        versionName = "1.0"
    }

    // Variantes originales
    flavorDimensions += "modo"

    productFlavors {

        create("vulnerable") {

            dimension = "modo"

            applicationIdSuffix = ".vulnerable"
            versionNameSuffix = "-vuln"

            resValue(
                "string",
                "app_name",
                "BiblioSec (VULN)"
            )

            buildConfigField(
                "boolean",
                "SECURE_MODE",
                "false"
            )
        }

        create("segura") {

            dimension = "modo"

            applicationIdSuffix = ".segura"
            versionNameSuffix = "-seg"

            resValue(
                "string",
                "app_name",
                "BiblioSec (SEGURA)"
            )

            buildConfigField(
                "boolean",
                "SECURE_MODE",
                "true"
            )
        }
    }

    buildFeatures {

        buildConfig = true
        resValues = true
    }

    buildTypes {

        getByName("debug") {
        }

        getByName("release") {

            isMinifyEnabled = true
            isShrinkResources = true

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {

        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

sqldelight {

    databases {

        create("BibliotecaDatabase") {

            packageName.set("ec.edu.bibliosec.db")
        }
    }
}