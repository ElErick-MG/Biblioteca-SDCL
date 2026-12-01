package ec.edu.bibliosec.security

/** Sesión en memoria para pruebas JVM; no persiste nada en disco. */
private var sesionJvm: DatosSesion? = null

actual fun ahoraMilis(): Long = System.currentTimeMillis()

actual fun crearSesionSegura(context: Any): SessionStore = object : SessionStore {
    override fun guardar(datos: DatosSesion) { sesionJvm = datos }
    override fun leer(): DatosSesion? = sesionJvm
    override fun limpiar() { sesionJvm = null }
}
