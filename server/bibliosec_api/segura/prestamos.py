"""Préstamos en modo SEGURA (parte 2).

Controles:
- BOLA (API1:2023, VULN-09): el usuario sale siempre del token; un usuarioId
  ajeno en la query o en el cuerpo se rechaza con 403. El detalle de un
  préstamo solo lo ve su dueño o el bibliotecario.
- BFLA (API5:2023, VULN-09): las listas de pendientes/aprobados y el cambio de
  estado exigen el rol BIBLIOTECARIO, leído de la BD en cada petición.
- VULN-04: días, código, observación, libro y estado pasan por los validadores
  del servidor; el estado nuevo sigue una tabla de transiciones.
- Regla de negocio: máximo 3 préstamos activos (PENDIENTE o APROBADO) por
  usuario, con la fila del usuario bloqueada para que dos peticiones
  simultáneas no se salten el tope.
"""

import datetime as dt

from flask import Blueprint, abort, current_app, g, jsonify, request

from ..comun import prestamo_json
from ..db import conexion
from ..seguridad import politica, validadores
from ..seguridad.politica import Accion
from .rutas import cuerpo_json, exigir_mismo_usuario, requiere

bp = Blueprint("prestamos_segura", __name__)

MAX_ACTIVOS = 3

# Estado nuevo -> estados desde los que se puede llegar a él.
TRANSICIONES = {
    "APROBADO": {"PENDIENTE"},
    "RECHAZADO": {"PENDIENTE"},
    "DEVUELTO": {"APROBADO"},
}


def _error_si_invalido(error, mensaje=None):
    if error:
        abort(400, mensaje or error)


@bp.get("/prestamos")
@requiere(Accion.VER_MIS_PRESTAMOS)
def mis_prestamos():
    exigir_mismo_usuario(request.args.get("usuarioId"))
    with conexion() as conn:
        filas = conn.execute(
            "SELECT * FROM prestamo WHERE usuario_id = %s ORDER BY id DESC",
            (g.usuario["id"],),
        ).fetchall()
    return jsonify([prestamo_json(f) for f in filas])


@bp.get("/prestamos/<int:prestamo_id>")
@requiere(Accion.VER_MIS_PRESTAMOS)
def detalle(prestamo_id):
    if validadores.identificador(prestamo_id):
        abort(404, "Préstamo no encontrado")
    with conexion() as conn:
        fila = conn.execute("SELECT * FROM prestamo WHERE id = %s", (prestamo_id,)).fetchone()
    if fila is None:
        abort(404, "Préstamo no encontrado")
    es_dueno = fila["usuario_id"] == g.usuario["id"]
    if not es_dueno and not politica.puede(g.usuario["rol"], Accion.VER_ADMIN):
        current_app.logger.warning(
            "bola_bloqueado usuario_id=%s prestamo_id=%s", g.usuario["id"], prestamo_id
        )
        abort(403, "Solo puede ver sus propios préstamos")
    return jsonify(prestamo_json(fila))


@bp.post("/prestamos")
@requiere(Accion.SOLICITAR_PRESTAMO)
def solicitar():
    datos = cuerpo_json()
    exigir_mismo_usuario(datos.get("usuarioId"))

    libro_id = datos.get("libroId")
    dias = datos.get("dias")
    codigo = datos.get("codigoEstudiante")
    observacion = datos.get("observacion")
    if observacion is None:
        observacion = ""
    _error_si_invalido(validadores.identificador(libro_id), "libroId inválido")
    _error_si_invalido(validadores.dias(dias))
    _error_si_invalido(validadores.codigo_estudiante(codigo))
    _error_si_invalido(validadores.observacion(observacion))

    usuario_id = g.usuario["id"]
    with conexion() as conn:
        # Serializa las solicitudes del mismo usuario hasta el commit.
        conn.execute("SELECT id FROM usuario WHERE id = %s FOR UPDATE", (usuario_id,))
        libro = conn.execute(
            "SELECT copias_disponibles, restringido FROM libro WHERE id = %s", (int(libro_id),)
        ).fetchone()
        oculto = libro is not None and libro["restringido"] and not politica.puede(
            g.usuario["rol"], Accion.VER_RESTRINGIDOS
        )
        if libro is None or oculto:
            abort(404, "Libro no encontrado")
        if libro["copias_disponibles"] < 1:
            abort(409, "Libro sin copias disponibles")

        activos = conn.execute(
            "SELECT count(*) AS n FROM prestamo "
            "WHERE usuario_id = %s AND estado IN ('PENDIENTE', 'APROBADO')",
            (usuario_id,),
        ).fetchone()["n"]
        if activos >= MAX_ACTIVOS:
            abort(409, f"Máximo {MAX_ACTIVOS} préstamos activos por lector")

        fila = conn.execute(
            "INSERT INTO prestamo (libro_id, usuario_id, codigo_estudiante, dias, observacion) "
            "VALUES (%s, %s, %s, %s, %s) RETURNING *",
            (int(libro_id), usuario_id, codigo.strip(), int(dias), observacion.strip()),
        ).fetchone()

    current_app.logger.info("prestamo_creado id=%s usuario_id=%s", fila["id"], usuario_id)
    return jsonify(prestamo_json(fila)), 201


@bp.get("/prestamos/pendientes")
@requiere(Accion.APROBAR_PRESTAMO)
def pendientes():
    with conexion() as conn:
        filas = conn.execute(
            "SELECT * FROM prestamo WHERE estado = 'PENDIENTE' ORDER BY id"
        ).fetchall()
    return jsonify([prestamo_json(f) for f in filas])


@bp.get("/prestamos/aprobados")
@requiere(Accion.MARCAR_DEVOLUCION)
def aprobados():
    with conexion() as conn:
        filas = conn.execute(
            "SELECT * FROM prestamo WHERE estado = 'APROBADO' ORDER BY id DESC"
        ).fetchall()
    return jsonify([prestamo_json(f) for f in filas])


@bp.patch("/prestamos/<int:prestamo_id>/estado")
@requiere(Accion.VER_ADMIN)
def cambiar_estado(prestamo_id):
    datos = cuerpo_json()
    estado = datos.get("estado")
    _error_si_invalido(validadores.estado_prestamo(estado))
    accion = Accion.MARCAR_DEVOLUCION if estado == "DEVUELTO" else Accion.APROBAR_PRESTAMO
    if not politica.puede(g.usuario["rol"], accion):
        abort(403, "Acceso denegado")
    if validadores.identificador(prestamo_id):
        abort(404, "Préstamo no encontrado")

    with conexion() as conn:
        actual = conn.execute(
            "SELECT estado FROM prestamo WHERE id = %s FOR UPDATE", (prestamo_id,)
        ).fetchone()
        if actual is None:
            abort(404, "Préstamo no encontrado")
        if actual["estado"] not in TRANSICIONES[estado]:
            abort(409, f"No se puede pasar de {actual['estado']} a {estado}")
        devolucion = dt.datetime.now(dt.timezone.utc) if estado == "DEVUELTO" else None
        fila = conn.execute(
            "UPDATE prestamo SET estado = %s, fecha_devolucion = %s WHERE id = %s RETURNING *",
            (estado, devolucion, prestamo_id),
        ).fetchone()

    current_app.logger.info(
        "prestamo_estado id=%s estado=%s por_usuario_id=%s", prestamo_id, estado, g.usuario["id"]
    )
    return jsonify(prestamo_json(fila))
