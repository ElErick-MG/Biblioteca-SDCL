package ec.edu.bibliosec.server.services

import ec.edu.bibliosec.db.BibliotecaDatabase
import ec.edu.bibliosec.db.Usuario
import ec.edu.bibliosec.server.dto.LoginResponse
import ec.edu.bibliosec.server.dto.UsuarioDto
import ec.edu.bibliosec.server.security.JwtConfig
import ec.edu.bibliosec.server.security.PasswordHasher
import java.util.UUID

class AuthService(database: BibliotecaDatabase) {

    private val queries = database.bibliotecaQueries

    private val hasher = PasswordHasher()

    private val hashFicticio = hasher.hash(
        UUID.randomUUID().toString()
    )

    fun login(
        username: String,
        password: String
    ): LoginResponse? {

        val usuario = queries.loginSeguro(username)
            .executeAsOneOrNull()

        val valido = hasher.verify(
            password,
            usuario?.password ?: hashFicticio
        )

        if (!valido || usuario == null) {
            return null
        }

        return LoginResponse(
            token = JwtConfig.generarToken(usuario.id),
            expiresIn = JwtConfig.EXPIRACION_SEGUNDOS,
            usuario = convertirDto(usuario)
        )
    }

    fun obtenerUsuario(id: Long): UsuarioDto? {

        return queries.usuarioPorId(id)
            .executeAsOneOrNull()
            ?.let { convertirDto(it) }
    }

    private fun convertirDto(usuario: Usuario): UsuarioDto {

        return UsuarioDto(
            id = usuario.id,
            username = usuario.username,
            rol = usuario.rol,
            codigoEstudiante = usuario.codigoEstudiante,
            nombreCompleto = usuario.nombreCompleto
        )
    }
}