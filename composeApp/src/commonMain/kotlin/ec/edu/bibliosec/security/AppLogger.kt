package ec.edu.bibliosec.security

/**
 * Registro seguro (VULN-07): la implementación Android solo escribe en debug
 * y la de JVM es no-op. El llamador nunca debe pasar credenciales ni datos
 * personales: los mensajes son siempre literales fijos, sin interpolar secretos.
 */
object AppLogger {
    fun debug(tag: String, message: String) = registrarDebug(tag, message)
    fun error(tag: String, message: String) = registrarError(tag, message)
}

expect fun registrarDebug(tag: String, message: String)
expect fun registrarError(tag: String, message: String)
