package ec.edu.bibliosec.server.routes

import ec.edu.bibliosec.server.security.requerirRol
import ec.edu.bibliosec.server.services.AuthService
import ec.edu.bibliosec.server.services.LibroService
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun Route.adminRoutes(
    authService: AuthService,
    libroService: LibroService
) {

    authenticate("auth-jwt") {

        route("/api/admin") {

            get("/libros") {

                call.requerirRol(
                    authService,
                    "BIBLIOTECARIO"
                ) ?: return@get

                val libros = withContext(Dispatchers.IO) {
                    libroService.listarTodos()
                }

                call.response.headers.append(
                    HttpHeaders.CacheControl,
                    "no-store"
                )

                call.respond(
                    HttpStatusCode.OK,
                    libros
                )
            }
        }
    }
}