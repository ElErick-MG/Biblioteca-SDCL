"""Reseñas en modo VULNERABLE (parte 2). Cada falla está marcada con # VULN-n."""

from flask import Blueprint, jsonify, request

from ..comun import resena_json
from ..db import conexion

bp = Blueprint("resenas_vulnerable", __name__)


@bp.get("/libros/<int:libro_id>/resenas")
def listar(libro_id):
    with conexion() as conn:
        filas = conn.execute(
            "SELECT * FROM resena WHERE libro_id = %s ORDER BY id DESC", (libro_id,)
        ).fetchall()
    # VULN-03 (XSS almacenado): el comentario se devuelve tal como se guardó, sin
    # escapar. La app vulnerable lo pinta en un WebView con JavaScript activo.
    return jsonify([resena_json(f) for f in filas])


@bp.post("/libros/<int:libro_id>/resenas")
def agregar(libro_id):
    datos = request.get_json(silent=True) or {}
    with conexion() as conn:
        # VULN-09 (BOLA): el autor es el usuarioId que mande el cliente, sin token.
        # VULN-03 / VULN-04: el comentario se guarda sin validar ni sanitizar:
        # <img src=x onerror="alert('XSS')"> queda en la BD y se sirve a todos.
        fila = conn.execute(
            "INSERT INTO resena (libro_id, usuario_id, comentario) VALUES (%s, %s, %s) RETURNING *",
            (libro_id, datos.get("usuarioId"), datos.get("comentario")),
        ).fetchone()
    return jsonify(resena_json(fila)), 201
