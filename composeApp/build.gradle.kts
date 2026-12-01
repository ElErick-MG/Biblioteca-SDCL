plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.sqldelight)
    alias(libs.plugins.detekt)
    id("jacoco")   // cobertura real de validation/ y security/ (F6)
}

detekt {
    config.setFrom(files("../config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
    // El plugin no descubre automáticamente los source sets KMP.
    source = files(
        "src/commonMain/kotlin",
        "src/androidMain/kotlin",
        "src/jvmMain/kotlin",
        "src/commonTest/kotlin",
        "src/jvmTest/kotlin",
    )
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    // Target JVM sin UI: permite probar la BD con JdbcSqliteDriver en memoria (F1/F6).
    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.preview)
            implementation(libs.sqldelight.runtime)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.sqldelight.android.driver)
            implementation(libs.androidx.security.crypto)
        }

        jvmMain.dependencies {
            implementation(libs.sqldelight.sqlite.driver)
        }

        commonTest.dependencies {
            // kotlin.test es multiplataforma: las suites puras se ejecutan en JVM y Android.
            implementation(kotlin("test"))
        }

        jvmTest.dependencies {
            implementation(libs.junit)
        }
    }
}

android {
    namespace = "ec.edu.bibliosec"
    compileSdk = 36   // Compose 1.11 / androidx.activity 1.13 exigen API 36 para compilar

    defaultConfig {
        applicationId = "ec.edu.bibliosec"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    // Dos variantes instalables a la vez: .vulnerable y .segura (F0).
    flavorDimensions += "modo"
    productFlavors {
        create("vulnerable") {
            dimension = "modo"
            applicationIdSuffix = ".vulnerable"
            versionNameSuffix = "-vuln"
            resValue("string", "app_name", "BiblioSec (VULN)")
            buildConfigField("boolean", "SECURE_MODE", "false")
        }
        create("segura") {
            dimension = "modo"
            applicationIdSuffix = ".segura"
            versionNameSuffix = "-seg"
            resValue("string", "app_name", "BiblioSec (SEGURA)")
            buildConfigField("boolean", "SECURE_MODE", "true")
        }
    }

    buildFeatures {
        buildConfig = true
        resValues = true   // AGP 9 desactiva resValue por defecto; necesario para app_name por flavor
    }

    buildTypes {
        getByName("debug") { }

        getByName("release") {
            isMinifyEnabled = true      // mitigación VULN-08 (F5)
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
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

/**
 * F6: cobertura de las carpetas de seguridad y validación. El reporte se acota
 * a esos paquetes para medir exactamente el objetivo ≥80 % de la rúbrica.
 */
tasks.register<org.gradle.testing.jacoco.tasks.JacocoReport>("jacocoJvmTestReport") {
    dependsOn(tasks.named("jvmTest"))
    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(true)
    }
    sourceDirectories.setFrom(files(
        "src/commonMain/kotlin/ec/edu/bibliosec/validation",
        "src/commonMain/kotlin/ec/edu/bibliosec/security",
        "src/jvmMain/kotlin/ec/edu/bibliosec/security",
    ))
    classDirectories.setFrom(fileTree("build/classes/kotlin/jvm/main") {
        include("ec/edu/bibliosec/validation/**", "ec/edu/bibliosec/security/**")
    })
    // Solo el archivo JVM: los .exec de Android son output de otras tareas.
    executionData.setFrom(files("build/jacoco/jvmTest.exec"))
}
