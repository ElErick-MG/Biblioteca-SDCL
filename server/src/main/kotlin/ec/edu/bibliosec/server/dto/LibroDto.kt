package ec.edu.bibliosec.server.dto

import kotlinx.serialization.Serializable

@Serializable
data class LibroDto(
    val id: Long,
    val isbn: String,
    val titulo: String,
    val autor: String,
    val categoria: String,
    val copiasDisponibles: Long,
    val restringido: Boolean
)

@Serializable
data class ErrorDto(
    val error: String
)