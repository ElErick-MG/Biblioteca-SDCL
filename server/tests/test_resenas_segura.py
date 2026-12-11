"""Modo SEGURA, parte 2: reseñas. El XSS almacenado (VULN-03) y el BOLA fallan."""

import pytest

from .conftest import BASES, consultar, token_de

XSS = "<img src=x onerror=\"alert('XSS')\">"
XSS_ESCAPADO = "&lt;img src=x onerror=&quot;alert(&#39;XSS&#39;)&quot;&gt;"


def _auth(token):
    return {"Authorization": f"Bearer {token}"}


@pytest.fixture
def lector1(segura):
    return _auth(token_de(segura, "lector1", "lector123"))


@pytest.fixture
def biblio(segura):
    return _auth(token_de(segura, "biblio1", "admin123"))


def _publicar(cliente, headers, libro_id=1, **cuerpo):
    return cliente.post(f"/libros/{libro_id}/resenas", json=cuerpo, headers=headers)


def _total_resenas():
    return consultar(BASES["segura"], "SELECT count(*) FROM resena")[0][0]


def test_resenas_sin_token_401(segura):
    assert segura.get("/libros/1/resenas").status_code == 401
    assert segura.post("/libros/1/resenas", json={"comentario": "hola"}).status_code == 401


def test_listar_resenas(segura, lector1):
    datos = segura.get("/libros/1/resenas", headers=lector1).get_json()
    assert [r["id"] for r in datos] == [2, 1]
    assert datos[1] == {
        "id": 1, "libroId": 1, "usuarioId": 1,
        "comentario": "Excelente guia de buenas practicas.", "fecha": "2026-11-22T09:15:00Z",
    }


def test_agregar_resena_con_el_usuario_del_token(segura, lector1):
    respuesta = _publicar(segura, lector1, comentario="  Muy recomendable  ")
    assert respuesta.status_code == 201
    resena = respuesta.get_json()
    assert resena["usuarioId"] == 1 and resena["libroId"] == 1
    assert resena["comentario"] == "Muy recomendable"


def test_bola_resena_a_nombre_de_otro_403(segura, lector1):
    antes = _total_resenas()
    assert _publicar(segura, lector1, usuarioId=2, comentario="suplantado").status_code == 403
    assert _total_resenas() == antes


def test_vuln03_xss_se_devuelve_escapado(segura, lector1):
    respuesta = _publicar(segura, lector1, comentario=XSS)
    assert respuesta.status_code == 201
    assert respuesta.get_json()["comentario"] == XSS_ESCAPADO

    listado = segura.get("/libros/1/resenas", headers=lector1)
    assert listado.get_json()[0]["comentario"] == XSS_ESCAPADO
    assert "<img" not in listado.get_data(as_text=True)
    # La BD guarda el texto original validado; el escape se aplica al responder.
    ultimo = consultar(BASES["segura"], "SELECT comentario FROM resena ORDER BY id DESC LIMIT 1")
    assert ultimo[0][0] == XSS


def test_vuln03_script_escapado(segura, lector1):
    respuesta = _publicar(segura, lector1, comentario="<script>alert(document.cookie)</script>")
    assert respuesta.get_json()["comentario"] == "&lt;script&gt;alert(document.cookie)&lt;/script&gt;"


@pytest.mark.parametrize("comentario", ["", "   ", "x" * 201, "nul\x00", None, 123])
def test_comentario_invalido_400(segura, lector1, comentario):
    antes = _total_resenas()
    assert _publicar(segura, lector1, comentario=comentario).status_code == 400
    assert _total_resenas() == antes


def test_libro_inexistente_404(segura, lector1):
    assert segura.get("/libros/999/resenas", headers=lector1).status_code == 404
    assert _publicar(segura, lector1, libro_id=999, comentario="hola").status_code == 404


def test_libro_restringido_no_existe_para_un_lector(segura, lector1):
    assert segura.get("/libros/11/resenas", headers=lector1).status_code == 404
    assert _publicar(segura, lector1, libro_id=11, comentario="hola").status_code == 404


def test_bibliotecario_ve_resenas_de_un_restringido(segura, biblio):
    respuesta = segura.get("/libros/11/resenas", headers=biblio)
    assert respuesta.status_code == 200
    assert respuesta.get_json() == []


def test_respuesta_json_con_nosniff(segura, lector1):
    respuesta = segura.get("/libros/1/resenas", headers=lector1)
    assert respuesta.mimetype == "application/json"
    assert respuesta.headers["X-Content-Type-Options"] == "nosniff"
