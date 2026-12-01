package ec.edu.bibliosec.data.segura

import ec.edu.bibliosec.data.repo.AuthRepository
import ec.edu.bibliosec.data.toDomain
import ec.edu.bibliosec.db.BibliotecaDatabase
import ec.edu.bibliosec.domain.Usuario
import ec.edu.bibliosec.security.AppLogger
import ec.edu.bibliosec.security.PasswordHasher
import ec.edu.bibliosec.security.SessionStore
import ec.edu.bibliosec.security.DatosSesion
import ec.edu.bibliosec.security.ahoraMilis
import ec.edu.bibliosec.validation.ValidationResult
import ec.edu.bibliosec.validation.Validators

/**
 * Login seguro (VULN-01/VULN-05): consulta parametrizada, hash PBKDF2 verificado
 * en código, error genérico, limitación de intentos y sesión cifrada.
 */
class AuthRepositorySegura(
    private val database: BibliotecaDatabase,
    private val sesion: SessionStore,
    private val hasher: PasswordHasher = PasswordHasher(),
) : AuthRepository {

    private var intentosFallidos = 0
    private var bloqueoHasta = 0L

    @Suppress("ReturnCount") // guard clauses de autenticación: cada rechazo es inmediato
    override fun login(username: String, password: String): Usuario? {
        if (Validators.username(username) !is ValidationResult.Ok) return null
        if (ahoraMilis() < bloqueoHasta) return null

        // VULN-01: ' OR '1'='1' -- y biblio1'-- llegan como texto literal.
        val fila = database.bibliotecaQueries.loginSeguro(username.trim()).executeAsOneOrNull()
            ?: return loginRechazado()

        // VULN-05: la contraseña nunca viaja en la consulta ni se guarda en la sesión.
        if (!hasher.verify(password, fila.password)) return loginRechazado()

        intentosFallidos = 0
        sesion.guardar(
            DatosSesion(
                userId = fila.id,
                rol = fila.rol,
                expiraEn = ahoraMilis() + 30 * 60_000L,
            ),
        )
        AppLogger.debug("AUTH", "inicio de sesión correcto")
        return fila.toDomain()
    }

    private fun loginRechazado(): Usuario? {
        intentosFallidos++
        if (intentosFallidos >= MAX_INTENTOS) {
            bloqueoHasta = ahoraMilis() + BLOQUEO_MS
            intentosFallidos = 0
        }
        AppLogger.debug("AUTH", "inicio de sesión rechazado")
        return null
    }

    override fun usuarioPorId(id: Long): Usuario? =
        database.bibliotecaQueries.usuarioPorId(id).executeAsOneOrNull()?.toDomain()

    override fun cerrarSesion() {
        sesion.limpiar()
        AppLogger.debug("AUTH", "cierre de sesión")
    }

    private companion object {
        const val MAX_INTENTOS = 5
        const val BLOQUEO_MS = 30_000L
    }
}
