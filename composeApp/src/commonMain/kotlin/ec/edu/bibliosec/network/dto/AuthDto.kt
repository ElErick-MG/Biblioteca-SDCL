package ec.edu.bibliosec.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@Serializable
data class UsuarioDto(
    val id: Long,
    val username: String,
    val rol: String,
    val codigoEstudiante: String? = null,
    val nombreCompleto: String
)

@Serializable
data class LoginResponse(
    val token: String,
    val tokenType: String = "Bearer",
    val expiresIn: Long,
    val usuario: UsuarioDto
)