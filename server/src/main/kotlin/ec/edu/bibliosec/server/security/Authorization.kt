package ec.edu.bibliosec.server.security

import ec.edu.bibliosec.server.dto.ErrorDto
import ec.edu.bibliosec.server.dto.UsuarioDto
import ec.edu.bibliosec.server.services.AuthService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun ApplicationCall.requerirRol(
    authService: AuthService,
    rolRequerido: String
): UsuarioDto? {

    val usuarioId = principal<JWTPrincipal>()
        ?.payload
        ?.subject
        ?.toLongOrNull()

    if (usuarioId == null || usuarioId <= 0) {

        respond(
            HttpStatusCode.Unauthorized,
            ErrorDto("Sesion invalida")
        )

        return null
    }

    val usuario = withContext(Dispatchers.IO) {
        authService.obtenerUsuario(usuarioId)
    }

    if (usuario == null) {

        respond(
            HttpStatusCode.Unauthorized,
            ErrorDto("Sesion invalida")
        )

        return null
    }

    if (usuario.rol != rolRequerido) {

        respond(
            HttpStatusCode.Forbidden,
            ErrorDto("Permisos insuficientes")
        )

        return null
    }

    return usuario
}
