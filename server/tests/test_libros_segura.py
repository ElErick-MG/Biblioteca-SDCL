"""Modo SEGURA, parte 4: detalle y alta de libros (rutas que usa la app)."""

import pytest

from .conftest import BASES, consultar, token_de

NUEVO = {
    "isbn": "978-84-01-9999-9",
    "titulo": "Libro nuevo",
    "autor": "Autora",
    "categoria": "Seguridad",
    "copiasDisponibles": 2,
    "restringido": False,
}


def _auth(token):
    return {"Authorization": f"Bearer {token}"}


@pytest.fixture
def lector1(segura):
    return _auth(token_de(segura, "lector1", "lector123"))


@pytest.fixture
def biblio(segura):
    return _auth(token_de(segura, "biblio1", "admin123"))


def _total_libros():
    return consultar(BASES["segura"], "SELECT count(*) FROM libro")[0][0]


# GET /libros/{id} ---------------------------------------------------------


def test_detalle_sin_token_401(segura):
    assert segura.get("/libros/1").status_code == 401


def test_detalle_de_libro_publico(segura, lector1):
    respuesta = segura.get("/libros/1", headers=lector1)
    assert respuesta.status_code == 200
    libro = respuesta.get_json()
    assert libro["id"] == 1
    assert set(libro) == {"id", "isbn", "titulo", "autor", "categoria", "copiasDisponibles", "restringido"}
    assert libro["restringido"] is False


@pytest.mark.parametrize("libro_id", [11, 12, 13])
def test_restringido_no_existe_para_el_lector(segura, lector1, libro_id):
    """VULN-09: un lector no distingue un restringido de uno inexistente."""
    respuesta = segura.get(f"/libros/{libro_id}", headers=lector1)
    assert respuesta.status_code == 404
    assert respuesta.get_json() == {"error": "Libro no encontrado"}


def test_restringido_visible_para_el_bibliotecario(segura, biblio):
    respuesta = segura.get("/libros/11", headers=biblio)
    assert respuesta.status_code == 200
    assert respuesta.get_json()["restringido"] is True


@pytest.mark.parametrize("ruta", ["/libros/999", "/libros/0", f"/libros/{2**63}"])
def test_detalle_inexistente_404(segura, lector1, ruta):
    assert segura.get(ruta, headers=lector1).status_code == 404


# POST /libros -------------------------------------------------------------


def test_registrar_sin_token_401(segura):
    assert segura.post("/libros", json=NUEVO).status_code == 401


def test_bfla_lector_no_registra_libros_403(segura, lector1):
    antes = _total_libros()
    assert segura.post("/libros", json=NUEVO, headers=lector1).status_code == 403
    assert _total_libros() == antes


def test_bibliotecario_registra_un_libro(segura, biblio):
    respuesta = segura.post("/libros", json={**NUEVO, "titulo": "  Libro nuevo  "}, headers=biblio)
    assert respuesta.status_code == 201
    libro = respuesta.get_json()
    assert libro["titulo"] == "Libro nuevo"
    assert libro["copiasDisponibles"] == 2 and libro["restringido"] is False
    assert segura.get(f"/libros/{libro['id']}", headers=biblio).status_code == 200


def test_registrar_restringido(segura, biblio, lector1):
    libro = segura.post("/libros", json={**NUEVO, "restringido": True}, headers=biblio).get_json()
    assert libro["restringido"] is True
    assert segura.get(f"/libros/{libro['id']}", headers=lector1).status_code == 404


def test_isbn_repetido_409(segura, biblio):
    assert segura.post("/libros", json=NUEVO, headers=biblio).status_code == 201
    antes = _total_libros()
    respuesta = segura.post("/libros", json={**NUEVO, "titulo": "Otro"}, headers=biblio)
    assert respuesta.status_code == 409
    assert respuesta.get_json() == {"error": "Ya existe un libro con ese ISBN"}
    assert _total_libros() == antes


@pytest.mark.parametrize(
    "cambio, mensaje",
    [
        ({"isbn": "' OR 1=1 --"}, "ISBN inválido"),
        ({"isbn": "abc"}, "ISBN inválido"),
        ({"isbn": None}, "ISBN inválido"),
        ({"titulo": "   "}, "Título es obligatorio"),
        ({"autor": "x" * 121}, "Autor: máximo 120"),
        ({"categoria": "a\u0000b"}, "Categoría: caracteres de control"),
        ({"copiasDisponibles": 0}, "Copias debe estar entre 1 y 10000"),
        ({"copiasDisponibles": -5}, "Copias debe estar entre 1 y 10000"),
        ({"copiasDisponibles": True}, "Copias debe estar entre 1 y 10000"),
        ({"restringido": "si"}, "restringido debe ser true o false"),
    ],
)
def test_vuln04_alta_con_datos_invalidos_400(segura, biblio, cambio, mensaje):
    antes = _total_libros()
    respuesta = segura.post("/libros", json={**NUEVO, **cambio}, headers=biblio)
    assert respuesta.status_code == 400
    assert mensaje in respuesta.get_json()["error"]
    assert _total_libros() == antes


def test_cuerpo_no_json_400(segura, biblio):
    respuesta = segura.post("/libros", data="isbn=1", headers=biblio)
    assert respuesta.status_code == 400
