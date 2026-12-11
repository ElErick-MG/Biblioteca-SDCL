package ec.edu.bibliosec.data.vulnerable

import ec.edu.bibliosec.data.remoto.ClienteFlavor
import ec.edu.bibliosec.domain.Usuario

/**
 * Cliente de la API para el flavor vulnerable (parte 4). Material didáctico:
 * cada falla está marcada con su VULN.
 */
class ClienteVulnerable(private val sesion: SesionVulnerable) : ClienteFlavor {

    override fun guardarSesion(usuario: Usuario, token: String, expiraEnMilis: Long?) {
        // VULN-05: token sin expiración y la contraseña que devolvió la API, en
        // SharedPreferences sin cifrar (shared_prefs/session.xml).
        sesion.guardar(
            DatosSesionVulnerable(usuario.id, usuario.rol.name, usuario.username, usuario.password, token),
        )
        // VULN-07: credenciales y token en logcat (adb logcat -s AUTH).
        logSensible("AUTH login user=${usuario.username} pass=${usuario.password} token=$token")
    }

    // VULN-05: el token se usa sin comprobar expiración.
    override fun token(): String? = sesion.leer()?.token?.ifBlank { null }

    override fun cerrarSesion() {
        sesion.limpiar()
        logSensible("AUTH logout")
    }

    // VULN-09 (BOLA): el cliente manda su usuarioId y la API vulnerable confía en él;
    // basta cambiarlo (en ZAP o con curl) para leer o crear datos de otro usuario.
    override fun usuarioIdEnPeticion(usuarioId: Long): Long? = usuarioId

    // VULN-03: el comentario llega crudo y se pinta en un WebView con JavaScript activo.
    override fun comentarioParaMostrar(comentario: String): String = comentario
}
