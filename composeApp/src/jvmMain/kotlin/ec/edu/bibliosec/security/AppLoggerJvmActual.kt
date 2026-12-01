package ec.edu.bibliosec.security

/** No-op: las pruebas JVM no emiten logs (VULN-07). */
actual fun registrarDebug(tag: String, message: String) = Unit

actual fun registrarError(tag: String, message: String) = Unit
