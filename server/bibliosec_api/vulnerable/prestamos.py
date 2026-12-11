"""Préstamos en modo VULNERABLE (parte 2). Cada falla está marcada con # VULN-n.

Mismas rutas y mismo JSON que el modo segura. Aquí no se pide token, se confía
en el usuarioId que manda el cliente y no se revisa el rol de nadie.
"""

import datetime as dt

from flask import Blueprint, abort, jsonify, request

from ..comun import prestamo_json
from ..db import conexion

bp = Blueprint("prestamos_vulnerable", __name__)


@bp.get("/prestamos")
def listar():
    usuario_id = request.args.get("usuarioId")
    with conexion() as conn:
        if usuario_id is None:
            # VULN-09 (API3:2023): sin usuarioId se listan los préstamos de TODOS.
            filas = conn.execute("SELECT * FROM prestamo ORDER BY id DESC").fetchall()
        else:
            # VULN-09 (BOLA, API1:2023): se devuelve lo del usuarioId que pida el
            # cliente, sin token ni verificación de dueño. Basta cambiar el número.
            filas = conn.execute(
                "SELECT * FROM prestamo WHERE usuario_id = %s::bigint ORDER BY id DESC",
                (usuario_id,),
            ).fetchall()
    return jsonify([prestamo_json(f) for f in filas])


@bp.get("/prestamos/<int:prestamo_id>")
def detalle(prestamo_id):
    # VULN-09 (BOLA): cualquier préstamo se lee por id, sea de quien sea.
    with conexion() as conn:
        fila = conn.execute("SELECT * FROM prestamo WHERE id = %s", (prestamo_id,)).fetchone()
    if fila is None:
        abort(404, "Préstamo no encontrado")
    return jsonify(prestamo_json(fila))


@bp.post("/prestamos")
def solicitar():
    datos = request.get_json(silent=True) or {}
    with conexion() as conn:
        # VULN-09 (BOLA): el usuarioId lo decide el cliente; se pide a nombre de otro.
        # VULN-04: días, código y observación se guardan sin validar (-5, "", 50 000 caracteres).
        # Tampoco hay tope de préstamos activos, ni control de copias o de libros restringidos.
        fila = conn.execute(
            "INSERT INTO prestamo (libro_id, usuario_id, codigo_estudiante, dias, observacion) "
            "VALUES (%s, %s, %s, %s, %s) RETURNING *",
            (
                datos.get("libroId"),
                datos.get("usuarioId"),
                datos.get("codigoEstudiante", ""),
                datos.get("dias"),
                datos.get("observacion"),
            ),
        ).fetchone()
    return jsonify(prestamo_json(fila)), 201


@bp.get("/prestamos/pendientes")
def pendientes():
    # VULN-09 (BFLA, API5:2023): función de bibliotecario sin token ni rol.
    with conexion() as conn:
        filas = conn.execute(
            "SELECT * FROM prestamo WHERE estado = 'PENDIENTE' ORDER BY id"
        ).fetchall()
    return jsonify([prestamo_json(f) for f in filas])


@bp.get("/prestamos/aprobados")
def aprobados():
    # VULN-09 (BFLA): igual que pendientes.
    with conexion() as conn:
        filas = conn.execute(
            "SELECT * FROM prestamo WHERE estado = 'APROBADO' ORDER BY id DESC"
        ).fetchall()
    return jsonify([prestamo_json(f) for f in filas])


@bp.patch("/prestamos/<int:prestamo_id>/estado")
def cambiar_estado(prestamo_id):
    datos = request.get_json(silent=True) or {}
    estado = datos.get("estado")
    devolucion = dt.datetime.now(dt.timezone.utc) if estado == "DEVUELTO" else None
    with conexion() as conn:
        # VULN-09 (BFLA): cualquiera, incluso sin token, aprueba, rechaza o marca devoluciones.
        # VULN-04: no se valida el estado ni la transición (PENDIENTE -> DEVUELTO, etc.).
        fila = conn.execute(
            "UPDATE prestamo SET estado = %s, fecha_devolucion = %s WHERE id = %s RETURNING *",
            (estado, devolucion, prestamo_id),
        ).fetchone()
    if fila is None:
        abort(404, "Préstamo no encontrado")
    return jsonify(prestamo_json(fila))
