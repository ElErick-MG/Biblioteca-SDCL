"""Detalle y alta de libros en modo VULNERABLE (parte 4). Cada falla está marcada con # VULN-n."""

from flask import Blueprint, abort, jsonify, request

from ..comun import libro_json
from ..db import conexion

bp = Blueprint("libros_vulnerable", __name__)


@bp.get("/libros/<int:libro_id>")
def detalle(libro_id):
    # VULN-09 (BOLA): sin token y sin mirar el rol; los libros restringidos
    # (11, 12 y 13) se leen con solo cambiar el id en la URL.
    with conexion() as conn:
        fila = conn.execute("SELECT * FROM libro WHERE id = %s", (libro_id,)).fetchone()
    if fila is None:
        abort(404)
    return jsonify(libro_json(fila))


@bp.post("/libros")
def registrar():
    datos = request.get_json(silent=True) or {}
    # VULN-09 (BFLA): cualquiera, incluso sin token, registra libros.
    # VULN-04: sin validar ISBN, textos ni copias (acepta copiasDisponibles = -5).
    # Un ISBN repetido o un campo nulo revientan en la BD y el manejador de
    # errores vulnerable devuelve el mensaje interno de PostgreSQL.
    with conexion() as conn:
        fila = conn.execute(
            "INSERT INTO libro (isbn, titulo, autor, categoria, copias_disponibles, restringido) "
            "VALUES (%s, %s, %s, %s, %s, %s) RETURNING *",
            (
                datos.get("isbn"),
                datos.get("titulo"),
                datos.get("autor"),
                datos.get("categoria"),
                datos.get("copiasDisponibles"),
                1 if datos.get("restringido") else 0,
            ),
        ).fetchone()
    return jsonify(libro_json(fila)), 201
