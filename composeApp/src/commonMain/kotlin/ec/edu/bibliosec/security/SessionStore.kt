package ec.edu.bibliosec.security

/**
 * Sesión cifrada (VULN-05): solo userId, rol, expiración y el token de la API;
 * nunca la contraseña. Parte 4: el token JWT de la API segura vive aquí
 * (EncryptedSharedPreferences en Android).
 */
data class DatosSesion(
    val userId: Long,
    val rol: String,
    val expiraEn: Long,
    val token: String = "",
) {
    fun vigente(ahora: Long = ahoraMilis()): Boolean = ahora < expiraEn

    /** El token nunca aparece en logs ni en mensajes de error. */
    override fun toString(): String =
        "DatosSesion(userId=$userId, rol=$rol, expiraEn=$expiraEn, token=${if (token.isEmpty()) "" else "***"})"
}

interface SessionStore {
    fun guardar(datos: DatosSesion)
    fun leer(): DatosSesion?
    fun limpiar()
}

/** Reloj de plataforma para comprobar la expiración sin dependencias extra. */
expect fun ahoraMilis(): Long

/** En Android usa EncryptedSharedPreferences (Keystore); en JVM, memoria volátil. */
expect fun crearSesionSegura(context: Any): SessionStore
