"""API REST de BiblioSec.

Un mismo código con dos modos, elegidos con la variable MODO:
- segura: controles aplicados; es la que se despliega en la nube.
- vulnerable: laboratorio con fallas intencionales; solo en localhost.
"""

import logging

from flask import Flask, jsonify, request
from werkzeug.exceptions import HTTPException
from werkzeug.middleware.proxy_fix import ProxyFix

from . import config, db, siembra
from .comun import salud
from .extensiones import limiter


def create_app(overrides=None):
    cfg = config.cargar(overrides)
    segura = cfg["MODO"] == "segura"

    app = Flask(__name__)
    app.config.update(cfg)
    app.json.sort_keys = False
    logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s: %(message)s")
    app.logger.setLevel(logging.INFO)

    if segura:
        # API4:2023: cuerpos grandes se rechazan con 413.
        app.config["MAX_CONTENT_LENGTH"] = 16 * 1024
    if cfg["DETRAS_DE_PROXY"]:
        # Render y otros proxies: la IP real del cliente y el esquema https.
        app.wsgi_app = ProxyFix(app.wsgi_app, x_for=1, x_proto=1)

    pool = db.crear_pool(cfg["DATABASE_URL"], cfg["POOL_MAX"])
    app.extensions[db.CLAVE_POOL] = pool
    siembra.inicializar(pool, hashear_claves=segura)

    limiter.init_app(app)
    app.register_blueprint(salud)

    if segura:
        from .segura import libros, prestamos, resenas, rutas

        for blueprint in (rutas.bp, libros.bp, prestamos.bp, resenas.bp):
            app.register_blueprint(blueprint)
        _errores_seguros(app)
        app.after_request(_cabeceras_seguras)
    else:
        from .vulnerable import libros, prestamos, resenas, rutas

        for blueprint in (rutas.bp, libros.bp, prestamos.bp, resenas.bp):
            app.register_blueprint(blueprint)
        _errores_vulnerables(app)

    app.logger.info("BiblioSec API iniciada en modo %s", cfg["MODO"])
    return app


def _respuesta_http(error):
    respuesta = jsonify(error=error.description or error.name)
    respuesta.status_code = error.code
    if error.code == 401:
        respuesta.headers["WWW-Authenticate"] = "Bearer"
    return respuesta


def _errores_seguros(app):
    app.register_error_handler(HTTPException, _respuesta_http)

    @app.errorhandler(Exception)
    def _interno(error):
        # El detalle queda en el log del servidor; el cliente recibe un mensaje genérico.
        app.logger.exception("error_interno ruta=%s", request.path)
        return jsonify(error="Error interno"), 500


def _errores_vulnerables(app):
    app.register_error_handler(HTTPException, _respuesta_http)

    @app.errorhandler(Exception)
    def _interno(error):
        # VULN-02 / CWE-209: el error de la BD se devuelve al cliente y facilita
        # la SQL Injection basada en errores.
        return jsonify(error=str(error), tipo=type(error).__name__), 500


def _cabeceras_seguras(respuesta):
    respuesta.headers["X-Content-Type-Options"] = "nosniff"
    respuesta.headers["X-Frame-Options"] = "DENY"
    respuesta.headers["Content-Security-Policy"] = "default-src 'none'; frame-ancestors 'none'"
    respuesta.headers["Referrer-Policy"] = "no-referrer"
    respuesta.headers["Cache-Control"] = "no-store"
    if request.is_secure:
        respuesta.headers["Strict-Transport-Security"] = "max-age=31536000; includeSubDomains"
    return respuesta
