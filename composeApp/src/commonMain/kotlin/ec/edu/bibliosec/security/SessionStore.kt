package ec.edu.bibliosec.security

/** Sesión cifrada (VULN-05): solo userId, rol y expiración; nunca contraseña. */
data class DatosSesion(
    val userId: Long,
    val rol: String,
    val expiraEn: Long,
) {
    fun vigente(ahora: Long = ahoraMilis()): Boolean = ahora < expiraEn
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
