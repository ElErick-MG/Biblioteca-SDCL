"""Control de acceso basado en roles (VULN-09), equivalente a AccessPolicy.kt.

Denegación por defecto: un rol desconocido no puede nada. El rol que se
evalúa siempre viene de la base de datos, nunca del cliente ni del token.
"""

from enum import Enum


class Accion(Enum):
    BUSCAR = "BUSCAR"
    SOLICITAR_PRESTAMO = "SOLICITAR_PRESTAMO"
    VER_MIS_PRESTAMOS = "VER_MIS_PRESTAMOS"
    LEER_RESENAS = "LEER_RESENAS"
    AGREGAR_RESENA = "AGREGAR_RESENA"
    VER_ADMIN = "VER_ADMIN"
    APROBAR_PRESTAMO = "APROBAR_PRESTAMO"
    REGISTRAR_LIBRO = "REGISTRAR_LIBRO"
    MARCAR_DEVOLUCION = "MARCAR_DEVOLUCION"
    VER_RESTRINGIDOS = "VER_RESTRINGIDOS"


_PERMISOS = {
    "LECTOR": frozenset({
        Accion.BUSCAR,
        Accion.SOLICITAR_PRESTAMO,
        Accion.VER_MIS_PRESTAMOS,
        Accion.LEER_RESENAS,
        Accion.AGREGAR_RESENA,
    }),
    "BIBLIOTECARIO": frozenset(Accion),
}


def puede(rol, accion):
    return accion in _PERMISOS.get(rol, frozenset())
