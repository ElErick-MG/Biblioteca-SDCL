package ec.edu.bibliosec.server

import ec.edu.bibliosec.server.data.DatabaseFactory
import ec.edu.bibliosec.server.dto.ErrorDto
import ec.edu.bibliosec.server.routes.adminRoutes
import ec.edu.bibliosec.server.routes.authRoutes
import ec.edu.bibliosec.server.routes.libroRoutes
import ec.edu.bibliosec.server.routes.prestamoRoutes
import ec.edu.bibliosec.server.routes.resenaRoutes
import ec.edu.bibliosec.server.security.JwtConfig
import ec.edu.bibliosec.server.services.AuthService
import ec.edu.bibliosec.server.services.LibroService
import ec.edu.bibliosec.server.services.PrestamoService
import ec.edu.bibliosec.server.services.ResenaService
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun main() {

    embeddedServer(
        Netty,
        port = 8080,
        host = "0.0.0.0",
        module = Application::module
    ).start(wait = true)
}

fun Application.module() {

    // Serializacion JSON
    install(ContentNegotiation) {
        json()
    }

    // Autenticacion JWT
    install(Authentication) {

        jwt("auth-jwt") {

            realm = JwtConfig.REALM

            verifier(JwtConfig.verifier)

            validate { credential ->

                val id = credential.payload.subject
                    ?.toLongOrNull()

                if (id != null && id > 0) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }

            challenge { _, _ ->

                call.respond(
                    HttpStatusCode.Unauthorized,
                    ErrorDto("Token invalido o expirado")
                )
            }
        }
    }

    // Base de datos
    val database = DatabaseFactory.crear()

    val queries = database.bibliotecaQueries

    // Servicios
    val libroService = LibroService(database)
    val authService = AuthService(database)
    val prestamoService = PrestamoService(database)
    val resenaService = ResenaService(database)

    // Logs
    log.info("Base de datos SQLite inicializada")

    log.info(
        "Libros registrados: " +
            queries.contarLibros().executeAsOne()
    )

    log.info(
        "Usuarios registrados: " +
            queries.contarUsuarios().executeAsOne()
    )

    log.info(
        "Usuarios con formato hash PBKDF2: " +
            queries.contarUsuariosConHash().executeAsOne()
    )

    log.info(
        "Prestamos registrados: " +
            queries.contarPrestamos().executeAsOne()
    )

    log.info(
        "Resenas registradas: " +
            queries.contarResenas().executeAsOne()
    )

    // Rutas de la API
    routing {

        get("/") {
            call.respondText(
                "Bienvenido a BiblioSec Server"
            )
        }

        get("/api/health") {

            call.respondText(
                """
                {
                    "status": "UP",
                    "service": "BiblioSec API",
                    "version": "1.0.0"
                }
                """.trimIndent(),
                ContentType.Application.Json
            )
        }

        get("/api/database/status") {

            val libros = queries.contarLibros()
                .executeAsOne()

            val restringidos = queries
                .contarLibrosRestringidos()
                .executeAsOne()

            call.respondText(
                """
                {
                    "database": "SQLite",
                    "status": "CONNECTED",
                    "libros": $libros,
                    "publicos": ${libros - restringidos},
                    "restringidos": $restringidos
                }
                """.trimIndent(),
                ContentType.Application.Json
            )
        }

        // Catalogo de libros
        libroRoutes(libroService)

        // Autenticacion de usuarios
        authRoutes(authService)

        // Rutas administrativas protegidas por RBAC
        adminRoutes(authService, libroService)

        // Gestion de prestamos
        prestamoRoutes(authService, prestamoService)

        // Gestion de resenas
        resenaRoutes(authService, resenaService)
    }
}