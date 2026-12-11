"""Fixtures de pruebas contra un PostgreSQL real (sin mocks).

Variable TEST_PG_URL: servidor de pruebas, sin nombre de base.
Por defecto: postgresql://postgres@localhost:5432
Las bases de prueba se crean y borran solas; sus nombres empiezan con
"test_" y el reinicio se niega a tocar cualquier otra base.
"""

import os

import psycopg
import pytest

from bibliosec_api import create_app
from bibliosec_api.db import CLAVE_POOL
from bibliosec_api.extensiones import limiter

BASE = os.environ.get("TEST_PG_URL", "postgresql://postgres@localhost:5432").rstrip("/")
BASES = {"segura": "test_bibliosec_segura", "vulnerable": "test_bibliosec_vuln"}
SECRETO = "s" * 48


@pytest.fixture(scope="session", autouse=True)
def _bases_de_prueba():
    with psycopg.connect(f"{BASE}/postgres", autocommit=True) as conn:
        for nombre in BASES.values():
            conn.execute(f'DROP DATABASE IF EXISTS "{nombre}" WITH (FORCE)')
            conn.execute(f'CREATE DATABASE "{nombre}"')
    yield


def _reiniciar(nombre):
    assert nombre.startswith("test_"), "solo se reinician bases de prueba"
    with psycopg.connect(f"{BASE}/{nombre}", autocommit=True) as conn:
        conn.execute("DROP SCHEMA public CASCADE")
        conn.execute("CREATE SCHEMA public")


@pytest.fixture
def crear_app():
    """Fábrica: crear_app("segura", reiniciar=True, **config)."""
    creadas = []

    def _crear(modo, reiniciar=True, **extra):
        nombre = BASES[modo]
        if reiniciar:
            _reiniciar(nombre)
        cfg = {
            "MODO": modo,
            "DATABASE_URL": f"{BASE}/{nombre}",
            "JWT_SECRET": SECRETO,
            "LIMITE_LOGIN": "1000 per minute",
            "POOL_MAX": 2,
        }
        cfg.update(extra)
        app = create_app(cfg)
        app.config["TESTING"] = True
        limiter.reset()
        creadas.append(app)
        return app

    yield _crear
    for app in creadas:
        app.extensions[CLAVE_POOL].close()


@pytest.fixture
def segura(crear_app):
    return crear_app("segura").test_client()


@pytest.fixture
def vulnerable(crear_app):
    return crear_app("vulnerable").test_client()


def login(cliente, username, password):
    return cliente.post("/auth/login", json={"username": username, "password": password})


def token_de(cliente, username, password):
    respuesta = login(cliente, username, password)
    assert respuesta.status_code == 200, respuesta.get_json()
    return respuesta.get_json()["token"]


def consultar(nombre_base, sql, params=None):
    with psycopg.connect(f"{BASE}/{nombre_base}") as conn:
        cursor = conn.execute(sql, params)
        return cursor.fetchall() if cursor.description else []
