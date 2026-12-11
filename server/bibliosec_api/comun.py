"""Piezas comunes a los dos modos: salud del servicio y formato JSON.

Las claves JSON van en camelCase para coincidir con los modelos de la app
(Modelos.kt): codigoEstudiante, nombreCompleto, copiasDisponibles, etc.
"""

import datetime as dt

from flask import Blueprint, current_app, jsonify

salud = Blueprint("salud", __name__)


@salud.get("/health")
def health():
    return jsonify(estado="ok", modo=current_app.config["MODO"])


def usuario_json(fila, incluir_password=False):
    datos = {
        "id": fila["id"],
        "username": fila["username"],
        "rol": fila["rol"],
        "codigoEstudiante": fila["codigo_estudiante"],
        "nombreCompleto": fila["nombre_completo"],
    }
    if incluir_password:
        datos["password"] = fila["password"]
    return datos


def libro_json(fila):
    return {
        "id": fila["id"],
        "isbn": fila["isbn"],
        "titulo": fila["titulo"],
        "autor": fila["autor"],
        "categoria": fila["categoria"],
        "copiasDisponibles": fila["copias_disponibles"],
        "restringido": bool(fila["restringido"]),
    }


def fecha_iso(valor):
    """TIMESTAMPTZ -> "2026-11-20T10:00:00Z", el formato de fechas de la app."""
    if valor is None:
        return None
    if isinstance(valor, dt.datetime):
        return valor.astimezone(dt.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
    return str(valor)


def prestamo_json(fila):
    return {
        "id": fila["id"],
        "libroId": fila["libro_id"],
        "usuarioId": fila["usuario_id"],
        "codigoEstudiante": fila["codigo_estudiante"],
        "dias": fila["dias"],
        "observacion": fila["observacion"],
        "estado": fila["estado"],
        "fechaSolicitud": fecha_iso(fila["fecha_solicitud"]),
        "fechaDevolucion": fecha_iso(fila["fecha_devolucion"]),
    }


def resena_json(fila):
    return {
        "id": fila["id"],
        "libroId": fila["libro_id"],
        "usuarioId": fila["usuario_id"],
        "comentario": fila["comentario"],
        "fecha": fecha_iso(fila["fecha"]),
    }
