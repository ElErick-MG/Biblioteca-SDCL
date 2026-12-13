package ec.edu.bibliosec.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class ErrorDto(
    val error: String
)