"""Reseñas en modo SEGURA (parte 2).

Controles:
- VULN-03: el comentario se valida al entrar y se devuelve escapado con el
  mismo mapeo que HtmlSanitizer.kt; la BD guarda el texto original.
- BOLA (VULN-09): el autor sale del token; un usuarioId ajeno da 403.
- Los libros restringidos no existen (404) para quien no puede verlos.
"""

from flask import Blueprint, abort, g, jsonify

from ..comun import resena_json
from ..db import conexion
from ..seguridad import politica, sanitizador, validadores
from ..seguridad.politica import Accion
from .rutas import cuerpo_json, exigir_mismo_usuario, requiere

bp = Blueprint("resenas_segura", __name__)


def _resena_escapada(fila):
    datos = resena_json(fila)
    datos["comentario"] = sanitizador.escapar(datos["comentario"])
    return datos


def _exigir_libro_visible(conn, libro_id):
    libro = None
    if not validadores.identificador(libro_id):
        libro = conn.execute("SELECT restringido FROM libro WHERE id = %s", (libro_id,)).fetchone()
    oculto = libro is not None and libro["restringido"] and not politica.puede(
        g.usuario["rol"], Accion.VER_RESTRINGIDOS
    )
    if libro is None or oculto:
        abort(404, "Libro no encontrado")


@bp.get("/libros/<int:libro_id>/resenas")
@requiere(Accion.LEER_RESENAS)
def listar(libro_id):
    with conexion() as conn:
        _exigir_libro_visible(conn, libro_id)
        filas = conn.execute(
            "SELECT * FROM resena WHERE libro_id = %s ORDER BY id DESC", (libro_id,)
        ).fetchall()
    return jsonify([_resena_escapada(f) for f in filas])


@bp.post("/libros/<int:libro_id>/resenas")
@requiere(Accion.AGREGAR_RESENA)
def agregar(libro_id):
    datos = cuerpo_json()
    exigir_mismo_usuario(datos.get("usuarioId"))
    comentario = datos.get("comentario")
    error = validadores.comentario(comentario)
    if error:
        abort(400, error)

    with conexion() as conn:
        _exigir_libro_visible(conn, libro_id)
        fila = conn.execute(
            "INSERT INTO resena (libro_id, usuario_id, comentario) VALUES (%s, %s, %s) RETURNING *",
            (libro_id, g.usuario["id"], comentario.strip()),
        ).fetchone()
    return jsonify(_resena_escapada(fila)), 201
