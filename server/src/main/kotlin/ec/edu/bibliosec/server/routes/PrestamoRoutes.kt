package ec.edu.bibliosec.server.routes

import ec.edu.bibliosec.server.dto.ActualizarEstadoPrestamoRequest
import ec.edu.bibliosec.server.dto.CrearPrestamoRequest
import ec.edu.bibliosec.server.dto.ErrorDto
import ec.edu.bibliosec.server.security.requerirRol
import ec.edu.bibliosec.server.services.AuthService
import ec.edu.bibliosec.server.services.PrestamoException
import ec.edu.bibliosec.server.services.PrestamoService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun Route.prestamoRoutes(
    authService: AuthService,
    prestamoService: PrestamoService
) {

    authenticate("auth-jwt") {

        // ==========================================
        // RUTAS DEL LECTOR
        // ==========================================

        route("/api/prestamos") {

            // Solicitar un prestamo
            post {

                val usuario = call.requerirRol(
                    authService,
                    "LECTOR"
                ) ?: return@post

                val request = try {

                    call.receive<CrearPrestamoRequest>()

                } catch (e: BadRequestException) {

                    call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorDto("Solicitud invalida")
                    )

                    return@post
                }

                call.ejecutarPrestamo(
                    HttpStatusCode.Created
                ) {
                    prestamoService.crear(
                        usuario,
                        request
                    )
                }
            }

            // Consultar prestamos propios
            get("/mis-prestamos") {

                val usuario = call.requerirRol(
                    authService,
                    "LECTOR"
                ) ?: return@get

                call.ejecutarPrestamo {

                    prestamoService.listarMisPrestamos(
                        usuario
                    )
                }
            }
        }

        // ==========================================
        // RUTAS DEL BIBLIOTECARIO
        // ==========================================

        route("/api/admin/prestamos") {

            // Consultar solicitudes pendientes
            get("/pendientes") {

                val usuario = call.requerirRol(
                    authService,
                    "BIBLIOTECARIO"
                ) ?: return@get

                call.ejecutarPrestamo {

                    prestamoService.listarPendientes(
                        usuario
                    )
                }
            }

            // Consultar prestamos aprobados
            get("/aprobados") {

                val usuario = call.requerirRol(
                    authService,
                    "BIBLIOTECARIO"
                ) ?: return@get

                call.ejecutarPrestamo {

                    prestamoService.listarAprobados(
                        usuario
                    )
                }
            }

            // Aprobar, rechazar o devolver
            patch("/{id}/estado") {

                val usuario = call.requerirRol(
                    authService,
                    "BIBLIOTECARIO"
                ) ?: return@patch

                val prestamoId = call.parameters["id"]
                    ?.toLongOrNull()

                if (prestamoId == null || prestamoId <= 0) {

                    call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorDto("ID de prestamo invalido")
                    )

                    return@patch
                }

                val request = try {

                    call.receive<ActualizarEstadoPrestamoRequest>()

                } catch (e: BadRequestException) {

                    call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorDto("Solicitud invalida")
                    )

                    return@patch
                }

                call.ejecutarPrestamo {

                    prestamoService.actualizarEstado(
                        usuario = usuario,
                        prestamoId = prestamoId,
                        nuevoEstado = request.estado
                    )
                }
            }
        }
    }
}

// ==========================================
// MANEJO DE RESPUESTAS Y ERRORES
// ==========================================

private suspend inline fun <reified T : Any>
    ApplicationCall.ejecutarPrestamo(
        status: HttpStatusCode = HttpStatusCode.OK,
        crossinline operacion: () -> T
    ) {

    response.headers.append(
        HttpHeaders.CacheControl,
        "no-store"
    )

    try {

        val resultado = withContext(Dispatchers.IO) {
            operacion()
        }

        respond(status, resultado)

    } catch (e: PrestamoException) {

        respond(
            HttpStatusCode.fromValue(e.codigo),
            ErrorDto(e.message ?: "Error de prestamo")
        )
    }
}