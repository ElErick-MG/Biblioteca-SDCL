"""Configuración, siembra y compatibilidad del hash con la app Kotlin."""

import pytest

from bibliosec_api import create_app
from bibliosec_api.seguridad import hasher, validadores

from .conftest import BASE, BASES, consultar

# Generado con la misma lógica de PasswordHasherJvmActual.kt para "lector123".
HASH_DE_LA_APP_KOTLIN = "120000:XMtyr5Z2dUa/JWzVB+VHTg==:XP96LVZiwC+YigqyQVAxxySlrXia2zAOi/6q5HFMhrQ="


def test_health_informa_el_modo(segura, vulnerable):
    assert segura.get("/health").get_json() == {"estado": "ok", "modo": "segura"}
    assert vulnerable.get("/health").get_json() == {"estado": "ok", "modo": "vulnerable"}


def test_no_arranca_en_modo_segura_con_secreto_corto():
    with pytest.raises(RuntimeError, match="JWT_SECRET"):
        create_app({"MODO": "segura", "DATABASE_URL": f"{BASE}/{BASES['segura']}", "JWT_SECRET": "corto"})


def test_no_arranca_con_modo_desconocido():
    with pytest.raises(RuntimeError, match="MODO"):
        create_app({"MODO": "demo", "DATABASE_URL": "postgresql://x"})


def test_siembra_crea_los_datos_de_la_app(crear_app):
    crear_app("segura")
    nombre = BASES["segura"]
    assert consultar(nombre, "SELECT count(*) FROM usuario")[0][0] == 3
    assert consultar(nombre, "SELECT count(*) FROM libro")[0][0] == 13
    assert consultar(nombre, "SELECT count(*) FROM libro WHERE restringido = 1")[0][0] == 3
    assert consultar(nombre, "SELECT count(*) FROM prestamo")[0][0] == 2
    assert consultar(nombre, "SELECT count(*) FROM resena")[0][0] == 2


def test_hallazgo_6_reiniciar_no_borra_datos(crear_app):
    """La app móvil borraba todo en cada arranque; el servidor siembra solo si está vacía."""
    crear_app("segura")
    nombre = BASES["segura"]
    consultar(nombre, "INSERT INTO resena (libro_id, usuario_id, comentario) VALUES (2, 1, 'nueva')")
    claves_antes = consultar(nombre, "SELECT password FROM usuario ORDER BY id")

    crear_app("segura", reiniciar=False)  # segundo arranque sobre la misma BD

    assert consultar(nombre, "SELECT count(*) FROM resena")[0][0] == 3
    assert consultar(nombre, "SELECT count(*) FROM usuario")[0][0] == 3
    assert consultar(nombre, "SELECT password FROM usuario ORDER BY id") == claves_antes


def test_hash_compatible_con_la_app_kotlin():
    assert hasher.verificar("lector123", HASH_DE_LA_APP_KOTLIN)
    assert not hasher.verificar("otra", HASH_DE_LA_APP_KOTLIN)


def test_hash_formato_y_salt_distinto():
    a, b = hasher.generar("clave"), hasher.generar("clave")
    assert a != b
    assert a.startswith("120000:") and a.count(":") == 2
    assert hasher.verificar("clave", a)


@pytest.mark.parametrize("almacenado", ["", "texto-plano", "1:2", "x:y:z", "120000:@@@:@@@", None])
def test_hash_malformado_no_verifica(almacenado):
    assert not hasher.verificar("clave", almacenado)


def test_validadores_mismas_reglas_que_la_app():
    assert validadores.dias(7) is None and validadores.dias("15") is None
    assert validadores.dias(0) and validadores.dias(16) and validadores.dias("x") and validadores.dias(True)
    assert validadores.codigo_estudiante("E2024001") is None
    assert validadores.codigo_estudiante("e2024001") and validadores.codigo_estudiante("E202400")
    assert validadores.observacion("a" * 200) is None and validadores.observacion("a" * 201)
    assert validadores.observacion("linea\nnueva") is None and validadores.observacion("nul\x00")
    assert validadores.username("lector1") is None and validadores.username("' OR '1'='1' --")
    assert validadores.busqueda("O'Reilly") is None and validadores.busqueda("x" * 61)
    assert validadores.isbn("978-84-01-0001-1") is None and validadores.isbn("I-004") is None
    assert validadores.isbn("'; DROP--") and validadores.isbn("ABCD")
    assert validadores.copias(1) is None and validadores.copias(0) and validadores.copias(10_001)
