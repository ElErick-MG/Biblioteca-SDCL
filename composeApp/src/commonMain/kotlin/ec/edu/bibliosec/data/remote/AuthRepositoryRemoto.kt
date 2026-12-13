package ec.edu.bibliosec.data.remote

import ec.edu.bibliosec.domain.Rol
import ec.edu.bibliosec.domain.Usuario
import ec.edu.bibliosec.network.ApiClient
import ec.edu.bibliosec.network.ApiException

class AuthRepositoryRemoto(
    private val apiClient: ApiClient
) {

    suspend fun login(
        username: String,
        password: String,
        soloAdministrador: Boolean = false
    ): Usuario {

        try {

            val respuesta = apiClient.login(
                username = username.trim(),
                password = password
            )

            val usuario = respuesta.usuario.toDomain()

            if (
                soloAdministrador &&
                usuario.rol != Rol.BIBLIOTECARIO
            ) {
                throw ApiException(
                    statusCode = 403,
                    message = "Acceso denegado: se requiere rol BIBLIOTECARIO"
                )
            }

            return usuario

        } catch (e: Exception) {

            apiClient.cerrarSesion()

            throw e
        }
    }

    suspend fun usuarioActual(): Usuario {

        try {

            return apiClient
                .obtenerUsuarioActual()
                .toDomain()

        } catch (e: ApiException) {

            if (e.statusCode == 401) {
                apiClient.cerrarSesion()
            }

            throw e
        }
    }

    fun cerrarSesion() {
        apiClient.cerrarSesion()
    }
}