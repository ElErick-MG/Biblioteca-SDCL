"""Modo VULNERABLE, parte 2: BOLA, BFLA y VULN-04 SÍ funcionan (evidencia de explotación)."""

import pytest

from .conftest import BASES, consultar, login


def _sql(sql, params=None):
    return consultar(BASES["vulnerable"], sql, params)


def _solicitar(cliente, **datos):
    cuerpo = {"libroId": 2, "usuarioId": 1, "codigoEstudiante": "E2024001", "dias": 7, "observacion": "obs"}
    cuerpo.update(datos)
    return cliente.post("/prestamos", json=cuerpo)


def test_bola_prestamos_de_otro_usuario_sin_token(vulnerable):
    datos = vulnerable.get("/prestamos", query_string={"usuarioId": 2}).get_json()
    assert [p["usuarioId"] for p in datos] == [2]
    assert datos[0]["observacion"] == "Consulta de examen"


def test_sin_usuario_id_se_listan_todos_los_prestamos(vulnerable):
    datos = vulnerable.get("/prestamos").get_json()
    assert {p["usuarioId"] for p in datos} == {1, 2}


def test_bola_detalle_de_cualquier_prestamo(vulnerable):
    respuesta = vulnerable.get("/prestamos/2")
    assert respuesta.status_code == 200
    assert respuesta.get_json()["usuarioId"] == 2


def test_bola_solicitar_a_nombre_de_otro(vulnerable):
    respuesta = _solicitar(vulnerable, libroId=3, usuarioId=2, codigoEstudiante="E2024002")
    assert respuesta.status_code == 201
    nuevo = respuesta.get_json()
    assert nuevo["usuarioId"] == 2
    assert _sql("SELECT usuario_id FROM prestamo WHERE id = %s", (nuevo["id"],))[0][0] == 2


def test_vuln04_acepta_los_payloads_invalidos(vulnerable):
    respuesta = _solicitar(vulnerable, codigoEstudiante="", dias=-5, observacion="x" * 50_000)
    assert respuesta.status_code == 201
    prestamo = respuesta.get_json()
    assert prestamo["dias"] == -5
    assert prestamo["codigoEstudiante"] == ""
    assert len(prestamo["observacion"]) == 50_000


def test_vuln04_dias_fuera_de_rango_y_codigo_con_sql(vulnerable):
    respuesta = _solicitar(vulnerable, dias=9999, codigoEstudiante="'; DROP--")
    assert respuesta.status_code == 201
    assert respuesta.get_json()["dias"] == 9999


def test_sin_tope_de_prestamos_activos(vulnerable):
    for libro_id in (2, 3, 5, 6, 7):
        assert _solicitar(vulnerable, libroId=libro_id).status_code == 201
    activos = _sql(
        "SELECT count(*) FROM prestamo WHERE usuario_id = 1 AND estado IN ('PENDIENTE', 'APROBADO')"
    )[0][0]
    assert activos == 6


def test_presta_libros_restringidos(vulnerable):
    assert _solicitar(vulnerable, libroId=11).status_code == 201


@pytest.mark.parametrize("ruta", ["/prestamos/pendientes", "/prestamos/aprobados"])
def test_bfla_listas_del_bibliotecario_sin_token(vulnerable, ruta):
    assert vulnerable.get(ruta).status_code == 200


def test_bfla_aprobar_sin_token(vulnerable):
    respuesta = vulnerable.patch("/prestamos/1/estado", json={"estado": "APROBADO"})
    assert respuesta.status_code == 200
    assert respuesta.get_json()["estado"] == "APROBADO"
    assert [p["id"] for p in vulnerable.get("/prestamos/aprobados").get_json()] == [1]


def test_bfla_lector_aprueba_con_su_propio_token(vulnerable):
    token = login(vulnerable, "lector1", "lector123").get_json()["token"]
    respuesta = vulnerable.patch(
        "/prestamos/2/estado", json={"estado": "APROBADO"}, headers={"Authorization": f"Bearer {token}"}
    )
    assert respuesta.status_code == 200
    assert _sql("SELECT estado FROM prestamo WHERE id = 2")[0][0] == "APROBADO"


def test_transiciones_sin_validar(vulnerable):
    respuesta = vulnerable.patch("/prestamos/1/estado", json={"estado": "DEVUELTO"})
    assert respuesta.status_code == 200
    assert respuesta.get_json()["estado"] == "DEVUELTO"
    assert respuesta.get_json()["fechaDevolucion"].endswith("Z")
