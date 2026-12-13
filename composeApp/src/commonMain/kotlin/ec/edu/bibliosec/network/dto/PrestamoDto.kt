package ec.edu.bibliosec.network.dto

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
    val observacion: String? = null,
    val estado: String,
    val fechaSolicitud: String,
    val fechaDevolucion: String? = null
)

@Serializable
data class ActualizarEstadoPrestamoRequest(
    val estado: String
)