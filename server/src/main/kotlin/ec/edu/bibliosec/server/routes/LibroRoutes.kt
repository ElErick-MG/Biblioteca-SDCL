package ec.edu.bibliosec.server.routes

import ec.edu.bibliosec.server.dto.ErrorDto
import ec.edu.bibliosec.server.services.LibroService
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun Route.libroRoutes(service: LibroService) {

    route("/api/libros") {

        get {

            val busqueda = call.request
                .queryParameters["q"]
                ?.trim() ?: ""

            if (busqueda.length > 100) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorDto("Busqueda demasiado larga")
                )
                return@get
            }

            val libros = withContext(Dispatchers.IO) {
                service.listarPublicos(busqueda)
            }

            call.respond(HttpStatusCode.OK, libros)
        }

        get("/{id}") {

            val id = call.parameters["id"]?.toLongOrNull()

            if (id == null || id <= 0) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorDto("ID de libro invalido")
                )
                return@get
            }

            val libro = withContext(Dispatchers.IO) {
                service.obtenerPorId(id)
            }

            if (libro == null) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ErrorDto("Libro no encontrado")
                )
                return@get
            }

            call.respond(HttpStatusCode.OK, libro)
        }
    }
}