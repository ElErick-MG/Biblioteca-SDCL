import java.net.URI
import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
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

    // Target JVM sin UI: pruebas de la lógica común y del cliente de la API con MockEngine (F6).
    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.preview)
            // Parte 4: cliente de la API (Ktor + kotlinx.serialization) y coroutines.
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.core)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.security.crypto)
            implementation(libs.ktor.client.android)
        }

        commonTest.dependencies {
            // kotlin.test es multiplataforma: las suites puras se ejecutan en JVM y Android.
            implementation(kotlin("test"))
        }

        jvmTest.dependencies {
            implementation(libs.junit)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
            // Pruebas de integración opcionales contra la API real (BIBLIOSEC_API_*).
            implementation(libs.ktor.client.okhttp)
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

    // Firma release: lee keystore.properties (raíz del repo, NO versionado). Si no existe
    // (p. ej. en CI), la release se genera sin firmar como antes.
    val propsFirma = rootProject.file("keystore.properties")
    val firmaRelease = if (propsFirma.exists()) {
        val p = Properties().apply { propsFirma.inputStream().use { load(it) } }
        signingConfigs.create("release") {
            storeFile = file(p.getProperty("storeFile"))
            storePassword = p.getProperty("storePassword")
            keyAlias = p.getProperty("keyAlias")
            keyPassword = p.getProperty("keyPassword")
        }
    } else {
        null
    }

    buildTypes {
        getByName("debug") { }

        getByName("release") {
            signingConfig = firmaRelease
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

/**
 * Parte 4: URL de la API por flavor y tipo de build (BuildConfig.API_URL).
 * Se configura con propiedades de Gradle (gradle.properties o -P...):
 *  - bibliosec.apiUrl.vulnerable   → solo hosts locales (regla del enunciado).
 *  - bibliosec.apiUrl.seguraDebug  → https, o http solo hacia hosts locales.
 *  - bibliosec.apiUrl.segura       → release segura: https obligatorio (Render).
 * Una URL que no cumpla detiene la compilación en vez de generar un APK inseguro.
 */
val hostsLocales = setOf("10.0.2.2", "10.0.3.2", "127.0.0.1", "localhost")

fun urlApi(flavor: String, buildType: String): String {
    val (propiedad, porDefecto) = when {
        flavor == "vulnerable" -> "bibliosec.apiUrl.vulnerable" to "http://10.0.2.2:8081"
        buildType == "release" -> "bibliosec.apiUrl.segura" to "https://bibliosec-api.invalid"
        else -> "bibliosec.apiUrl.seguraDebug" to "http://10.0.2.2:8080"
    }
    val url = providers.gradleProperty(propiedad).orNull?.trim()?.trimEnd('/')
        ?.takeIf { it.isNotEmpty() } ?: porDefecto
    val uri = URI(url)
    val esLocal = uri.host in hostsLocales
    val valida = when {
        flavor == "vulnerable" -> esLocal && uri.scheme in setOf("http", "https")
        buildType == "release" -> uri.scheme == "https" && !uri.host.isNullOrBlank()
        else -> uri.scheme == "https" || (uri.scheme == "http" && esLocal)
    }
    if (!valida) {
        throw GradleException(
            "$propiedad=$url no es válida para $flavor/$buildType: la vulnerable solo apunta a " +
                "localhost/10.0.2.2 y la segura usa https (http solo hacia localhost en debug).",
        )
    }
    return url
}

androidComponents {
    onVariants { variant ->
        val url = urlApi(variant.flavorName.orEmpty(), variant.buildType.orEmpty())
        variant.buildConfigFields?.put(
            "API_URL",
            com.android.build.api.variant.BuildConfigField("String", "\"$url\"", "URL base de la API BiblioSec"),
        )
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
