"""Rutas del modo VULNERABLE (laboratorio). Cada falla está marcada con # VULN-n.

Mismas rutas y mismo formato JSON que el modo segura, para que la app use un
solo cliente: la misma petición da resultados distintos según el modo.
"""

import jwt
from flask import Blueprint, current_app, jsonify, request

from ..comun import libro_json, usuario_json
from ..db import conexion

bp = Blueprint("vulnerable", __name__)

# VULN-05 / VULN-08: secreto JWT débil y escrito en el código fuente.
SECRETO_JWT = "bibliosec"


@bp.post("/auth/login")
def login():
    datos = request.get_json(silent=True) or {}
    username = str(datos.get("username", ""))
    password = str(datos.get("password", ""))

    # VULN-07: credenciales escritas en el log (se ven con `docker logs`).
    current_app.logger.info("AUTH login user=%s pass=%s", username, password)

    # VULN-01: SQL armado por concatenación. Payloads:  ' OR '1'='1' --   y   biblio1'--
    sql = "SELECT * FROM usuario WHERE username = '" + username + "' AND password = '" + password + "'"
    with conexion() as conn:
        fila = conn.execute(sql).fetchone()
    if fila is None:
        return jsonify(error="Usuario o contraseña incorrectos"), 401

    # VULN-05: token sin expiración, con el rol adentro y firmado con un secreto débil.
    token = jwt.encode({"sub": str(fila["id"]), "rol": fila["rol"]}, SECRETO_JWT, algorithm="HS256")
    # VULN-05 / API3:2023: la respuesta incluye la contraseña del usuario.
    return jsonify(token=token, usuario=usuario_json(fila, incluir_password=True))


def _rol_sin_verificar():
    # VULN-09: el rol se lee del token SIN verificar la firma. Basta editar el
    # JWT (por ejemplo en ZAP) y poner "rol": "BIBLIOTECARIO".
    token = request.headers.get("Authorization", "").removeprefix("Bearer ").strip()
    if not token:
        return "LECTOR"
    try:
        return jwt.decode(token, options={"verify_signature": False}).get("rol", "LECTOR")
    except jwt.PyJWTError:
        return "LECTOR"


@bp.get("/libros")
def libros():
    q = request.args.get("q", "")
    if _rol_sin_verificar() == "BIBLIOTECARIO":
        # VULN-02: concatenación directa, sin validar longitud.
        sql = (
            "SELECT * FROM libro WHERE titulo ILIKE '%" + q + "%' OR autor ILIKE '%" + q
            + "%' OR isbn ILIKE '%" + q + "%' ORDER BY id"
        )
    else:
        # VULN-02: el filtro restringido = 0 está dentro de cada AND. El payload
        #   %' OR restringido=1 --   comenta el resto y deja ver los restringidos.
        # Con  %' UNION SELECT id, username, password, rol, nombre_completo, 0, 0 FROM usuario --
        # se obtiene la tabla de usuarios con sus contraseñas.
        sql = (
            "SELECT * FROM libro WHERE titulo ILIKE '%" + q + "%' AND restringido = 0 OR autor ILIKE '%" + q
            + "%' AND restringido = 0 OR isbn ILIKE '%" + q + "%' AND restringido = 0 ORDER BY id"
        )
    with conexion() as conn:
        filas = conn.execute(sql).fetchall()
    return jsonify([libro_json(f) for f in filas])
