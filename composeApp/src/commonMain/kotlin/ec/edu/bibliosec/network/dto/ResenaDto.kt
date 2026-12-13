package ec.edu.bibliosec.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class CrearResenaRequest(
    val comentario: String
)

@Serializable
data class ResenaDto(
    val id: Long,
    val libroId: Long,
    val usuarioId: Long,
    val nombreUsuario: String,
    val comentario: String,
    val fecha: String
)