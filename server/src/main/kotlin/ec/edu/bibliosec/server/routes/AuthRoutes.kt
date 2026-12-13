package ec.edu.bibliosec.server.routes

import ec.edu.bibliosec.server.dto.ErrorDto
import ec.edu.bibliosec.server.dto.LoginRequest
import ec.edu.bibliosec.server.services.AuthService
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun Route.authRoutes(service: AuthService) {

    route("/api/auth") {

        post("/login") {

            val request = try {
                call.receive<LoginRequest>()
            } catch (e: BadRequestException) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorDto("Solicitud invalida")
                )
                return@post
            }

            val username = request.username.trim()

            if (
                username.isBlank() ||
                username.length > 100 ||
                request.password.isBlank() ||
                request.password.length > 128
            ) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorDto("Credenciales invalidas")
                )
                return@post
            }

            val resultado = withContext(Dispatchers.IO) {
                service.login(username, request.password)
            }

            if (resultado == null) {
                call.respond(
                    HttpStatusCode.Unauthorized,
                    ErrorDto("Usuario o contrasena incorrectos")
                )
                return@post
            }

            call.response.headers.append(
                HttpHeaders.CacheControl,
                "no-store"
            )

            call.respond(HttpStatusCode.OK, resultado)
        }

        authenticate("auth-jwt") {

            get("/me") {

                val id = call.principal<JWTPrincipal>()
                    ?.payload
                    ?.subject
                    ?.toLongOrNull()

                if (id == null) {
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        ErrorDto("Sesion invalida")
                    )
                    return@get
                }

                val usuario = withContext(Dispatchers.IO) {
                    service.obtenerUsuario(id)
                }

                if (usuario == null) {
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        ErrorDto("Sesion invalida")
                    )
                    return@get
                }

                call.response.headers.append(
                    HttpHeaders.CacheControl,
                    "no-store"
                )

                call.respond(HttpStatusCode.OK, usuario)
            }
        }
    }
}