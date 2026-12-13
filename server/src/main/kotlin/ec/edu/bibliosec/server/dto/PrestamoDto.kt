package ec.edu.bibliosec.server.dto

import kotlinx.serialization.Serializable

@Serializable
data class CrearPrestamoRequest(
    val libroId: Long,
    val dias: Long,
    val observacion: String? = null
)

@Serializable
data class PrestamoDto(
    val id: Long,
    val libroId: Long,
    val usuarioId: Long,
    val codigoEstudiante: String,
    val dias: Long,
    val observacion: String?,
    val estado: String,
    val fechaSolicitud: String,
    val fechaDevolucion: String?
)

@Serializable
data class ActualizarEstadoPrestamoRequest(
    val estado: String
)
