"""Modo SEGURA: los ataques de la parte 1 fallan (re-test automático)."""

import time

import jwt
import pytest

from bibliosec_api.seguridad import tokens

from .conftest import BASES, SECRETO, consultar, login, token_de

PAYLOADS_LOGIN = ["' OR '1'='1' --", "biblio1'--", "admin' --", "x' OR 1=1 --"]


def _auth(token):
    return {"Authorization": f"Bearer {token}"}


# ---------- Login (VULN-01, VULN-05) ----------

def test_contrasenas_guardadas_como_hash(segura):
    claves = [fila[0] for fila in consultar(BASES["segura"], "SELECT password FROM usuario")]
    assert all(c.startswith("120000:") for c in claves)
    assert "lector123" not in claves and "admin123" not in claves


def test_login_correcto_no_devuelve_la_contrasena(segura):
    respuesta = login(segura, "lector1", "lector123")
    assert respuesta.status_code == 200
    datos = respuesta.get_json()
    assert datos["token"] and datos["expiraEn"]
    assert datos["usuario"] == {
        "id": 1, "username": "lector1", "rol": "LECTOR",
        "codigoEstudiante": "E2024001", "nombreCompleto": "Ana Lector",
    }


def test_mismo_mensaje_para_usuario_inexistente_y_clave_mala(segura):
    a = login(segura, "noexiste", "lector123")
    b = login(segura, "lector1", "mala")
    assert a.status_code == b.status_code == 401
    assert a.get_json() == b.get_json() == {"error": "Usuario o contraseña incorrectos"}


@pytest.mark.parametrize("payload", PAYLOADS_LOGIN)
def test_vuln01_sqli_en_login_no_entra(segura, payload):
    assert login(segura, payload, "cualquiera").status_code == 401
    assert login(segura, "lector1", payload).status_code == 401


@pytest.mark.parametrize("cuerpo", [None, "texto", [], {"username": "lector1"}, {"username": 1, "password": 2}])
def test_login_cuerpo_invalido_400(segura, cuerpo):
    assert segura.post("/auth/login", json=cuerpo).status_code == 400


# ---------- Bloqueo por intentos (hallazgo 5) ----------

def test_hallazgo_5_bloqueo_persistido_en_bd(crear_app):
    cliente = crear_app("segura").test_client()
    for _ in range(5):
        assert login(cliente, "lector2", "mala").status_code == 401
    # Bloqueado: ni la contraseña correcta entra.
    assert login(cliente, "lector2", "lector456").status_code == 401
    bloqueo = consultar(BASES["segura"], "SELECT bloqueado_hasta FROM usuario WHERE username = 'lector2'")
    assert bloqueo[0][0] is not None

    # Reiniciar el servidor no libera el bloqueo (antes vivía en memoria).
    otro = crear_app("segura", reiniciar=False).test_client()
    assert login(otro, "lector2", "lector456").status_code == 401
    # Los demás usuarios no se ven afectados.
    assert login(otro, "lector1", "lector123").status_code == 200


def test_bloqueo_expira(crear_app):
    cliente = crear_app("segura", BLOQUEO_SEGUNDOS=1).test_client()
    for _ in range(5):
        login(cliente, "lector2", "mala")
    assert login(cliente, "lector2", "lector456").status_code == 401
    time.sleep(1.2)
    assert login(cliente, "lector2", "lector456").status_code == 200


def test_limite_de_peticiones_en_login(crear_app):
    cliente = crear_app("segura", LIMITE_LOGIN="3 per minute").test_client()
    codigos = [login(cliente, "lector1", "mala").status_code for _ in range(4)]
    assert codigos == [401, 401, 401, 429]


# ---------- Tokens (hallazgo 4) ----------

def test_libros_sin_token_401(segura):
    respuesta = segura.get("/libros")
    assert respuesta.status_code == 401
    assert respuesta.headers["WWW-Authenticate"] == "Bearer"


def test_hallazgo_4_token_vencido_rechazado(segura):
    vencido, _ = tokens.emitir(1, SECRETO, minutos=-1)
    assert segura.get("/libros", headers=_auth(vencido)).status_code == 401


def test_token_con_otro_secreto_rechazado(segura):
    falso, _ = tokens.emitir(3, "otro-secreto-de-al-menos-32-bytes!!", minutos=30)
    assert segura.get("/libros", headers=_auth(falso)).status_code == 401


def test_token_alg_none_rechazado(segura):
    sin_firma = jwt.encode({"sub": "3", "iat": 1, "exp": 9_999_999_999}, None, algorithm="none")
    assert segura.get("/libros", headers=_auth(sin_firma)).status_code == 401


def test_token_de_usuario_inexistente_rechazado(segura):
    fantasma, _ = tokens.emitir(999, SECRETO, minutos=30)
    assert segura.get("/libros", headers=_auth(fantasma)).status_code == 401


# ---------- Catálogo (VULN-02, VULN-09) ----------

def _libros(cliente, token, q=None):
    return cliente.get("/libros", query_string={} if q is None else {"q": q}, headers=_auth(token))


def test_lector_no_ve_restringidos(segura):
    datos = _libros(segura, token_de(segura, "lector1", "lector123")).get_json()
    assert len(datos) == 10
    assert not any(libro["restringido"] for libro in datos)


def test_bibliotecario_ve_restringidos(segura):
    datos = _libros(segura, token_de(segura, "biblio1", "admin123")).get_json()
    assert len(datos) == 13
    assert sum(libro["restringido"] for libro in datos) == 3


def test_busqueda_normal(segura):
    datos = _libros(segura, token_de(segura, "lector1", "lector123"), "clean").get_json()
    assert [libro["titulo"] for libro in datos] == ["Clean Code"]


def test_vuln02_payload_del_buscador_no_filtra_restringidos(segura):
    token = token_de(segura, "lector1", "lector123")
    respuesta = _libros(segura, token, "%' OR restringido=1 --")
    assert respuesta.status_code == 200
    assert respuesta.get_json() == []


def test_vuln02_union_no_expone_usuarios(segura):
    token = token_de(segura, "lector1", "lector123")
    corto = _libros(segura, token, "x' UNION SELECT * FROM usuario--")
    assert corto.status_code == 200 and corto.get_json() == []
    largo = _libros(segura, token, "%' UNION SELECT id, username, password, rol, nombre_completo, 0, 0 FROM usuario --")
    assert largo.status_code == 400


def test_comodines_like_se_buscan_como_texto(segura):
    token = token_de(segura, "lector1", "lector123")
    assert _libros(segura, token, "%").get_json() == []
    assert _libros(segura, token, "_").get_json() == []


def test_cabeceras_de_seguridad(segura):
    respuesta = segura.get("/health")
    assert respuesta.headers["X-Content-Type-Options"] == "nosniff"
    assert respuesta.headers["X-Frame-Options"] == "DENY"
    assert "default-src 'none'" in respuesta.headers["Content-Security-Policy"]
    assert respuesta.headers["Cache-Control"] == "no-store"


def test_errores_en_json_sin_detalles(segura):
    respuesta = segura.get("/no-existe")
    assert respuesta.status_code == 404
    assert set(respuesta.get_json()) == {"error"}


def test_cuerpo_demasiado_grande_413(segura):
    respuesta = segura.post("/auth/login", json={"username": "lector1", "password": "x" * 20_000})
    assert respuesta.status_code == 413
