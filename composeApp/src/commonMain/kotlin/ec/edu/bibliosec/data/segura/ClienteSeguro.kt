package ec.edu.bibliosec.data.segura

import ec.edu.bibliosec.data.remoto.ClienteFlavor
import ec.edu.bibliosec.domain.Usuario
import ec.edu.bibliosec.security.AppLogger
import ec.edu.bibliosec.security.DatosSesion
import ec.edu.bibliosec.security.HtmlSanitizer
import ec.edu.bibliosec.security.SessionStore
import ec.edu.bibliosec.security.ahoraMilis

/**
 * Cliente de la API para el flavor seguro (parte 4).
 *
 * - VULN-05: el JWT se guarda en [SessionStore] (EncryptedSharedPreferences con
 *   clave en Android Keystore) junto con userId, rol y expiración; la contraseña
 *   no se guarda nunca. Un token vencido no se envía.
 * - VULN-09 (BOLA): no se manda `usuarioId`; la API lo toma del token.
 * - VULN-07: solo mensajes fijos por AppLogger, sin token ni credenciales.
 */
class ClienteSeguro(private val sesion: SessionStore) : ClienteFlavor {

    override fun guardarSesion(usuario: Usuario, token: String, expiraEnMilis: Long?) {
        sesion.guardar(
            DatosSesion(
                userId = usuario.id,
                rol = usuario.rol.name,
                // Si la API no informa la expiración se asume la del servidor (30 min).
                expiraEn = expiraEnMilis ?: (ahoraMilis() + EXPIRACION_POR_DEFECTO_MS),
                token = token,
            ),
        )
        AppLogger.debug("API", "sesión iniciada")
    }

    override fun token(): String? {
        val datos = sesion.leer() ?: return null
        if (!datos.vigente()) {
            sesion.limpiar()
            AppLogger.debug("API", "sesión expirada")
            return null
        }
        return datos.token.ifBlank { null }
    }

    override fun cerrarSesion() {
        sesion.limpiar()
        AppLogger.debug("API", "sesión cerrada")
    }

    override fun usuarioIdEnPeticion(usuarioId: Long): Long? = null

    /**
     * VULN-03: la API segura devuelve el comentario escapado. La pantalla segura
     * lo pinta con `Text`, que no interpreta HTML, así que se decodifica para
     * mostrar el texto tal cual lo escribió el autor, sin ejecutar nada.
     */
    override fun comentarioParaMostrar(comentario: String): String = HtmlSanitizer.unescape(comentario)

    private companion object {
        const val EXPIRACION_POR_DEFECTO_MS = 30 * 60_000L
    }
}
