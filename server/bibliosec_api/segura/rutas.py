"""Rutas del modo SEGURA.

Controles aplicados en esta parte:
- VULN-01: login con consulta parametrizada, PBKDF2 y mensaje genérico.
- VULN-02: búsqueda parametrizada, con longitud máxima y comodines LIKE escapados.
- VULN-05: el hash nunca sale en las respuestas; token JWT que expira.
- VULN-09: el rol se lee de la BD en cada petición y se evalúa con la política.
- Hallazgo 5: el bloqueo por intentos fallidos se guarda en la BD.
- API4:2023: límite de peticiones en /auth/login.
"""

from functools import wraps

from flask import Blueprint, abort, current_app, g, jsonify, request

from ..comun import libro_json, usuario_json
from ..db import conexion
from ..extensiones import limiter
from ..seguridad import hasher, politica, tokens, validadores
from ..seguridad.politica import Accion

bp = Blueprint("segura", __name__)

MENSAJE_LOGIN = "Usuario o contraseña incorrectos"


def _usuario_autenticado():
    """Valida el token Bearer y devuelve el usuario leído de la BD."""
    tipo, _, token = request.headers.get("Authorization", "").partition(" ")
    if tipo.lower() != "bearer" or not token.strip():
        abort(401, "Sesión inválida o expirada")
    try:
        usuario_id = tokens.verificar(token.strip(), current_app.config["JWT_SECRET"])
    except tokens.TokenInvalido:
        abort(401, "Sesión inválida o expirada")
    with conexion() as conn:
        fila = conn.execute(
            "SELECT id, username, rol, codigo_estudiante, nombre_completo FROM usuario WHERE id = %s",
            (usuario_id,),
        ).fetchone()
    if fila is None:
        abort(401, "Sesión inválida o expirada")
    return fila


def requiere(accion):
    """Exige un token válido y que el rol (de la BD) permita la acción."""

    def decorador(vista):
        @wraps(vista)
        def envoltura(*args, **kwargs):
            g.usuario = _usuario_autenticado()
            if not politica.puede(g.usuario["rol"], accion):
                current_app.logger.warning(
                    "acceso_denegado usuario_id=%s accion=%s", g.usuario["id"], accion.value
                )
                abort(403, "Acceso denegado")
            return vista(*args, **kwargs)

        return envoltura

    return decorador


def cuerpo_json():
    datos = request.get_json(silent=True)
    if not isinstance(datos, dict):
        abort(400, "Cuerpo JSON inválido")
    return datos


def exigir_mismo_usuario(valor):
    """BOLA (API1:2023): el usuarioId que envíe el cliente debe ser el del token.

    El servidor nunca usa ese valor: el usuario siempre sale del token. Solo se
    compara para rechazar con 403 a quien intenta operar sobre datos ajenos.
    """
    if valor is None:
        return
    if validadores.identificador(valor) is not None or int(valor) != g.usuario["id"]:
        current_app.logger.warning(
            "bola_bloqueado usuario_id=%s ruta=%s", g.usuario["id"], request.endpoint
        )
        abort(403, "Solo puede operar con sus propios datos")


def _rechazo():
    return jsonify(error=MENSAJE_LOGIN), 401


@bp.post("/auth/login")
@limiter.limit(lambda: current_app.config["LIMITE_LOGIN"])
def login():
    datos = request.get_json(silent=True)
    if not isinstance(datos, dict):
        abort(400, "Cuerpo JSON inválido")
    username = datos.get("username")
    password = datos.get("password")
    if not isinstance(username, str) or not isinstance(password, str) or not password or len(password) > 128:
        abort(400, "Usuario y contraseña son obligatorios")

    ip = request.remote_addr
    if validadores.username(username) is not None:
        # Un payload como  ' OR '1'='1' --  ni siquiera llega a la BD.
        hasher.verificar(password, hasher.HASH_SENUELO)
        current_app.logger.warning("login_fallido motivo=usuario_invalido ip=%s", ip)
        return _rechazo()

    cfg = current_app.config
    with conexion() as conn:
        fila = conn.execute(
            "SELECT id, username, password, rol, codigo_estudiante, nombre_completo, "
            "(bloqueado_hasta IS NOT NULL AND bloqueado_hasta > now()) AS bloqueado "
            "FROM usuario WHERE username = %s FOR UPDATE",
            (username,),
        ).fetchone()

        if fila is None:
            hasher.verificar(password, hasher.HASH_SENUELO)
            current_app.logger.warning("login_fallido motivo=usuario_desconocido ip=%s", ip)
            return _rechazo()

        if fila["bloqueado"]:
            hasher.verificar(password, hasher.HASH_SENUELO)
            current_app.logger.warning("login_bloqueado usuario_id=%s ip=%s", fila["id"], ip)
            return _rechazo()

        if not hasher.verificar(password, fila["password"]):
            conn.execute(
                "UPDATE usuario SET "
                "bloqueado_hasta = CASE WHEN intentos_fallidos + 1 >= %(max)s "
                "  THEN now() + make_interval(secs => %(seg)s) ELSE bloqueado_hasta END, "
                "intentos_fallidos = CASE WHEN intentos_fallidos + 1 >= %(max)s "
                "  THEN 0 ELSE intentos_fallidos + 1 END "
                "WHERE id = %(id)s",
                {"max": cfg["MAX_INTENTOS"], "seg": cfg["BLOQUEO_SEGUNDOS"], "id": fila["id"]},
            )
            current_app.logger.warning("login_fallido motivo=clave usuario_id=%s ip=%s", fila["id"], ip)
            return _rechazo()

        conn.execute(
            "UPDATE usuario SET intentos_fallidos = 0, bloqueado_hasta = NULL WHERE id = %s",
            (fila["id"],),
        )

    token, expira = tokens.emitir(fila["id"], cfg["JWT_SECRET"], cfg["JWT_MINUTOS"])
    current_app.logger.info("login_correcto usuario_id=%s ip=%s", fila["id"], ip)
    return jsonify(token=token, expiraEn=expira.isoformat(), usuario=usuario_json(fila))


def _escapar_like(texto):
    """Hace que % y _ se busquen como texto literal y no como comodines."""
    return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")


@bp.get("/libros")
@requiere(Accion.BUSCAR)
def libros():
    q = request.args.get("q", "")
    error = validadores.busqueda(q)
    if error:
        abort(400, error)
    ver_restringidos = politica.puede(g.usuario["rol"], Accion.VER_RESTRINGIDOS)
    with conexion() as conn:
        filas = conn.execute(
            "SELECT id, isbn, titulo, autor, categoria, copias_disponibles, restringido FROM libro "
            "WHERE (%(ver_restringidos)s OR restringido = 0) "
            "AND (titulo ILIKE %(patron)s OR autor ILIKE %(patron)s OR isbn ILIKE %(patron)s) "
            "ORDER BY id",
            {"ver_restringidos": ver_restringidos, "patron": f"%{_escapar_like(q.strip())}%"},
        ).fetchall()
    return jsonify([libro_json(f) for f in filas])
