"""Detalle y alta de libros en modo SEGURA (parte 4: las usa la app).

Controles:
- VULN-09: el detalle de un libro restringido no existe (404) para quien no
  puede verlo; el alta exige REGISTRAR_LIBRO con el rol leído de la BD.
- VULN-04: allowlist y rangos en el servidor (mismas reglas que Validators.kt).
- Consultas parametrizadas; un ISBN repetido da 409 sin detalles de la BD.
"""

from flask import Blueprint, abort, g, jsonify

from ..comun import libro_json
from ..db import conexion
from ..seguridad import politica, validadores
from ..seguridad.politica import Accion
from .rutas import cuerpo_json, requiere

bp = Blueprint("libros_segura", __name__)


@bp.get("/libros/<int:libro_id>")
@requiere(Accion.BUSCAR)
def detalle(libro_id):
    fila = None
    if not validadores.identificador(libro_id):
        with conexion() as conn:
            fila = conn.execute(
                "SELECT id, isbn, titulo, autor, categoria, copias_disponibles, restringido "
                "FROM libro WHERE id = %s",
                (libro_id,),
            ).fetchone()
    oculto = fila is not None and fila["restringido"] and not politica.puede(
        g.usuario["rol"], Accion.VER_RESTRINGIDOS
    )
    if fila is None or oculto:
        abort(404, "Libro no encontrado")
    return jsonify(libro_json(fila))


def _validar_libro(datos):
    restringido = datos.get("restringido", False)
    errores = [
        validadores.isbn(datos.get("isbn")),
        validadores.texto(datos.get("titulo"), "Título"),
        validadores.texto(datos.get("autor"), "Autor"),
        validadores.texto(datos.get("categoria"), "Categoría"),
        validadores.copias(datos.get("copiasDisponibles")),
        None if isinstance(restringido, bool) else "restringido debe ser true o false",
    ]
    return [e for e in errores if e]


@bp.post("/libros")
@requiere(Accion.REGISTRAR_LIBRO)
def registrar():
    datos = cuerpo_json()
    errores = _validar_libro(datos)
    if errores:
        abort(400, " ".join(errores))

    with conexion() as conn:
        fila = conn.execute(
            "INSERT INTO libro (isbn, titulo, autor, categoria, copias_disponibles, restringido) "
            "VALUES (%s, %s, %s, %s, %s, %s) ON CONFLICT (isbn) DO NOTHING "
            "RETURNING id, isbn, titulo, autor, categoria, copias_disponibles, restringido",
            (
                datos["isbn"].strip(),
                datos["titulo"].strip(),
                datos["autor"].strip(),
                datos["categoria"].strip(),
                int(datos["copiasDisponibles"]),
                1 if datos.get("restringido", False) else 0,
            ),
        ).fetchone()
    if fila is None:
        abort(409, "Ya existe un libro con ese ISBN")
    return jsonify(libro_json(fila)), 201
