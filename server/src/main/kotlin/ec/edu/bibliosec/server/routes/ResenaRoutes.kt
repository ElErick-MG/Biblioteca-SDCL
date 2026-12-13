package ec.edu.bibliosec.server.routes

import ec.edu.bibliosec.server.dto.CrearResenaRequest
import ec.edu.bibliosec.server.dto.ErrorDto
import ec.edu.bibliosec.server.security.requerirRol
import ec.edu.bibliosec.server.services.AuthService
import ec.edu.bibliosec.server.services.ResenaService
import ec.edu.bibliosec.server.services.ResultadoResena
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun Route.resenaRoutes(
    authService: AuthService,
    resenaService: ResenaService
) {

    route("/api/libros/{id}/resenas") {

        // Consultar resenas publicas
        get {

            val libroId = call.parameters["id"]
                ?.toLongOrNull()

            if (libroId == null || libroId <= 0) {

                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorDto("ID de libro invalido")
                )

                return@get
            }

            val resenas = withContext(Dispatchers.IO) {

                resenaService.listarPorLibro(libroId)
            }

            if (resenas == null) {

                call.respond(
                    HttpStatusCode.NotFound,
                    ErrorDto("Libro no encontrado")
                )

                return@get
            }

            call.respond(
                HttpStatusCode.OK,
                resenas
            )
        }

        // Publicar resenas con autenticacion
        authenticate("auth-jwt") {

            post {

                // Verificar permisos del usuario
                val usuario = call.requerirRol(
                    authService,
                    "LECTOR"
                ) ?: return@post

                // Validar identificador del libro
                val libroId = call.parameters["id"]
                    ?.toLongOrNull()

                if (libroId == null || libroId <= 0) {

                    call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorDto("ID de libro invalido")
                    )

                    return@post
                }

                // Recibir y validar el JSON
                val request = try {

                    call.receive<CrearResenaRequest>()

                } catch (e: BadRequestException) {

                    call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorDto("Solicitud invalida")
                    )

                    return@post
                }

                // Ejecutar la logica de negocio
                val resultado = withContext(Dispatchers.IO) {

                    resenaService.crear(
                        libroId = libroId,
                        usuario = usuario,
                        comentario = request.comentario
                    )
                }

                // Evitar almacenamiento en cache
                call.response.headers.append(
                    HttpHeaders.CacheControl,
                    "no-store"
                )

                // Procesar resultado
                when (resultado) {

                    is ResultadoResena.Creada -> {

                        call.respond(
                            HttpStatusCode.Created,
                            resultado.resena
                        )
                    }

                    is ResultadoResena.Error -> {

                        call.respond(
                            HttpStatusCode.fromValue(
                                resultado.codigo
                            ),
                            ErrorDto(resultado.mensaje)
                        )
                    }
                }
            }
        }
    }
}