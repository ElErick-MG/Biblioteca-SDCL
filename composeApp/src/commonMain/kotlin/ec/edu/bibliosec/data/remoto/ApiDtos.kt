package ec.edu.bibliosec.data.remoto

import kotlinx.serialization.Serializable

/**
 * Formato JSON de la API BiblioSec (server/bibliosec_api/comun.py), en camelCase
 * como los modelos de dominio. Los campos que la API vulnerable puede devolver
 * nulos (porque guarda lo que llegue) son anulables para no romper la app.
 */
@Serializable
data class UsuarioDto(
    val id: Long,
    val username: String,
    val rol: String,
    val codigoEstudiante: String? = null,
    val nombreCompleto: String = "",
    // Solo la API vulnerable la envía (VULN-05 / API3:2023).
    val password: String? = null,
)

@Serializable
data class LoginRespuesta(
    val token: String,
    val usuario: UsuarioDto,
    // ISO-8601; solo la API segura emite tokens que expiran.
    val expiraEn: String? = null,
)

@Serializable
data class LibroDto(
    val id: Long,
    val isbn: String? = null,
    val titulo: String? = null,
    val autor: String? = null,
    val categoria: String? = null,
    val copiasDisponibles: Long? = null,
    val restringido: Boolean = false,
)

@Serializable
data class PrestamoDto(
    val id: Long,
    val libroId: Long? = null,
    val usuarioId: Long? = null,
    val codigoEstudiante: String? = null,
    val dias: Long? = null,
    val observacion: String? = null,
    val estado: String = "PENDIENTE",
    val fechaSolicitud: String? = null,
    val fechaDevolucion: String? = null,
)

@Serializable
data class ResenaDto(
    val id: Long,
    val libroId: Long? = null,
    val usuarioId: Long? = null,
    val comentario: String? = null,
    val fecha: String? = null,
)

@Serializable
data class ErrorDto(val error: String? = null)

@Serializable
data class LoginPeticion(val username: String, val password: String)

/** `usuarioId` es null en la app segura: la API lo toma del token. */
@Serializable
data class SolicitudPrestamo(
    val libroId: Long,
    val codigoEstudiante: String,
    val dias: Long,
    val observacion: String,
    val usuarioId: Long? = null,
)

@Serializable
data class CambioEstado(val estado: String)

@Serializable
data class NuevaResena(val comentario: String, val usuarioId: Long? = null)

@Serializable
data class NuevoLibro(
    val isbn: String,
    val titulo: String,
    val autor: String,
    val categoria: String,
    val copiasDisponibles: Long,
    val restringido: Boolean,
)
