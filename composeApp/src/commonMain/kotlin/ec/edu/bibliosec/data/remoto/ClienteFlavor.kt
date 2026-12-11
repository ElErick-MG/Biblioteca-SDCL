package ec.edu.bibliosec.data.remoto

import ec.edu.bibliosec.domain.Usuario

/**
 * Lo único que cambia entre flavors al hablar con la API (parte 4).
 * Implementaciones: `data.segura.ClienteSeguro` y `data.vulnerable.ClienteVulnerable`.
 */
interface ClienteFlavor {
    /** Guarda la sesión tras un login correcto. */
    fun guardarSesion(usuario: Usuario, token: String, expiraEnMilis: Long?)

    /** Token para `Authorization: Bearer`, o null si no hay sesión vigente. */
    fun token(): String?

    fun cerrarSesion()

    /** `usuarioId` que viaja en la query o el cuerpo; null = la API lo toma del token. */
    fun usuarioIdEnPeticion(usuarioId: Long): Long?

    /** Cómo se presenta un comentario de reseña recibido de la API. */
    fun comentarioParaMostrar(comentario: String): String
}
