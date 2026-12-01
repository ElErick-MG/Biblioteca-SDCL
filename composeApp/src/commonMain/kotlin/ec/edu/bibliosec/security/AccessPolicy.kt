package ec.edu.bibliosec.security

import ec.edu.bibliosec.domain.Rol

/** Acciones sensibles del sistema (VULN-09). */
enum class Accion {
    BUSCAR,
    SOLICITAR_PRESTAMO,
    AGREGAR_RESENA,
    VER_ADMIN,
    APROBAR_PRESTAMO,
    REGISTRAR_LIBRO,
    MARCAR_DEVOLUCION,
    VER_RESTRINGIDOS,
}

class AccesoDenegadoException(val accion: Accion) :
    RuntimeException("Acceso denegado: $accion")

/**
 * RBAC centralizado. Se invoca en tres capas: navegación (App), casos de uso
 * (AppState) y repositorios seguros. El rol siempre se obtiene de la BD por
 * userId; nunca se confía en el rol guardado en preferencias.
 */
object AccessPolicy {

    private val lector = setOf(
        Accion.BUSCAR,
        Accion.SOLICITAR_PRESTAMO,
        Accion.AGREGAR_RESENA,
    )
    private val bibliotecario = Accion.entries.toSet()

    fun puede(rol: Rol?, accion: Accion): Boolean = when (rol) {
        Rol.LECTOR -> accion in lector
        Rol.BIBLIOTECARIO -> accion in bibliotecario
        null -> false
    }

    fun require(rol: Rol?, accion: Accion) {
        if (!puede(rol, accion)) throw AccesoDenegadoException(accion)
    }
}
