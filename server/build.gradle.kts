plugins {
    kotlin("jvm") version "2.4.10"
    kotlin("plugin.serialization") version "2.4.10"
    id("app.cash.sqldelight") version "2.4.1"
    application
}

group = "ec.edu.bibliosec"
version = "1.0.0"

val ktorVersion = "3.1.3"

dependencies {

    // Servidor Ktor
    implementation("io.ktor:ktor-server-core-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-netty-jvm:$ktorVersion")

    // Serializacion JSON
    implementation("io.ktor:ktor-server-content-negotiation-jvm:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:$ktorVersion")

    // Base de datos
    implementation("app.cash.sqldelight:sqlite-driver:2.4.1")

    // Logs
    implementation("ch.qos.logback:logback-classic:1.5.18")

    // Autenticacion JWT
    implementation("io.ktor:ktor-server-auth-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-auth-jwt-jvm:$ktorVersion")
}

sqldelight {
    databases {
        create("BibliotecaDatabase") {
            packageName.set("ec.edu.bibliosec.db")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(
            org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
        )
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
}

application {
    mainClass.set("ec.edu.bibliosec.server.ApplicationKt")
}