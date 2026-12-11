"""Modo VULNERABLE, parte 2: XSS almacenado (VULN-03) y BOLA en reseñas SÍ funcionan."""

from .conftest import BASES, consultar

XSS = "<img src=x onerror=\"alert('XSS')\">"


def test_listar_resenas_sin_token(vulnerable):
    respuesta = vulnerable.get("/libros/1/resenas")
    assert respuesta.status_code == 200
    assert len(respuesta.get_json()) == 2


def test_vuln03_xss_almacenado_se_devuelve_sin_escapar(vulnerable):
    assert vulnerable.post("/libros/1/resenas", json={"usuarioId": 1, "comentario": XSS}).status_code == 201
    datos = vulnerable.get("/libros/1/resenas").get_json()
    assert datos[0]["comentario"] == XSS
    assert consultar(BASES["vulnerable"], "SELECT comentario FROM resena ORDER BY id DESC LIMIT 1")[0][0] == XSS


def test_vuln03_script_almacenado(vulnerable):
    payload = "<script>alert(document.cookie)</script>"
    vulnerable.post("/libros/2/resenas", json={"usuarioId": 1, "comentario": payload})
    assert vulnerable.get("/libros/2/resenas").get_json()[0]["comentario"] == payload


def test_bola_resena_a_nombre_de_otro_sin_token(vulnerable):
    respuesta = vulnerable.post("/libros/1/resenas", json={"usuarioId": 2, "comentario": "no lo escribí yo"})
    assert respuesta.status_code == 201
    assert respuesta.get_json()["usuarioId"] == 2


def test_vuln04_comentario_sin_limite(vulnerable):
    respuesta = vulnerable.post("/libros/1/resenas", json={"usuarioId": 1, "comentario": "x" * 50_000})
    assert respuesta.status_code == 201
    assert len(respuesta.get_json()["comentario"]) == 50_000


def test_resenas_de_libros_restringidos(vulnerable):
    assert vulnerable.get("/libros/11/resenas").status_code == 200
    assert vulnerable.post("/libros/11/resenas", json={"usuarioId": 1, "comentario": "visto"}).status_code == 201
