"""Modo SEGURA, parte 2: préstamos. Los ataques BOLA/BFLA/VULN-04 fallan (re-test)."""

import pytest

from .conftest import BASES, consultar, token_de

LECTOR1, LECTOR2, BIBLIO = 1, 2, 3
VALIDO = {"libroId": 2, "codigoEstudiante": "E2024001", "dias": 7, "observacion": "Para el examen"}


def _auth(token):
    return {"Authorization": f"Bearer {token}"}


@pytest.fixture
def lector1(segura):
    return _auth(token_de(segura, "lector1", "lector123"))


@pytest.fixture
def lector2(segura):
    return _auth(token_de(segura, "lector2", "lector456"))


@pytest.fixture
def biblio(segura):
    return _auth(token_de(segura, "biblio1", "admin123"))


def _solicitar(cliente, headers, **cambios):
    return cliente.post("/prestamos", json={**VALIDO, **cambios}, headers=headers)


def _estado(cliente, headers, prestamo_id, estado):
    return cliente.patch(f"/prestamos/{prestamo_id}/estado", json={"estado": estado}, headers=headers)


def _sql(sql, params=None):
    return consultar(BASES["segura"], sql, params)


def _total_prestamos():
    return _sql("SELECT count(*) FROM prestamo")[0][0]


# ---------- GET /prestamos: el usuario sale del token (BOLA) ----------

def test_mis_prestamos_salen_del_token(segura, lector1):
    datos = segura.get("/prestamos", headers=lector1).get_json()
    assert datos == [{
        "id": 1, "libroId": 1, "usuarioId": LECTOR1, "codigoEstudiante": "E2024001", "dias": 7,
        "observacion": "Para el proyecto de seguridad", "estado": "PENDIENTE",
        "fechaSolicitud": "2026-11-20T10:00:00Z", "fechaDevolucion": None,
    }]


def test_usuario_id_propio_en_la_query_se_acepta(segura, lector1):
    respuesta = segura.get("/prestamos", query_string={"usuarioId": LECTOR1}, headers=lector1)
    assert respuesta.status_code == 200
    assert [p["id"] for p in respuesta.get_json()] == [1]


def test_bola_usuario_id_ajeno_403(segura, lector1):
    respuesta = segura.get("/prestamos", query_string={"usuarioId": LECTOR2}, headers=lector1)
    assert respuesta.status_code == 403
    assert "Consulta de examen" not in respuesta.get_data(as_text=True)


@pytest.mark.parametrize("valor", ["abc", "", "1 OR 1=1", "-1", "0"])
def test_bola_usuario_id_malformado_403(segura, lector1, valor):
    assert segura.get("/prestamos", query_string={"usuarioId": valor}, headers=lector1).status_code == 403


def test_bibliotecario_tampoco_lista_prestamos_ajenos_por_query(segura, biblio):
    assert segura.get("/prestamos", query_string={"usuarioId": LECTOR1}, headers=biblio).status_code == 403


@pytest.mark.parametrize("metodo, ruta", [
    ("get", "/prestamos"),
    ("get", "/prestamos/1"),
    ("get", "/prestamos/pendientes"),
    ("get", "/prestamos/aprobados"),
    ("post", "/prestamos"),
    ("patch", "/prestamos/1/estado"),
])
def test_prestamos_sin_token_401(segura, metodo, ruta):
    respuesta = getattr(segura, metodo)(ruta, json={"estado": "APROBADO", **VALIDO})
    assert respuesta.status_code == 401


# ---------- GET /prestamos/{id} ----------

def test_detalle_del_dueno(segura, lector1):
    respuesta = segura.get("/prestamos/1", headers=lector1)
    assert respuesta.status_code == 200
    assert respuesta.get_json()["usuarioId"] == LECTOR1


def test_bola_detalle_de_otro_403(segura, lector1):
    respuesta = segura.get("/prestamos/2", headers=lector1)
    assert respuesta.status_code == 403
    assert "Consulta de examen" not in respuesta.get_data(as_text=True)


def test_bibliotecario_ve_cualquier_detalle(segura, biblio):
    respuesta = segura.get("/prestamos/2", headers=biblio)
    assert respuesta.status_code == 200
    assert respuesta.get_json()["usuarioId"] == LECTOR2


@pytest.mark.parametrize("prestamo_id", [999, 0, 99_999_999_999_999_999_999])
def test_detalle_inexistente_404(segura, lector1, prestamo_id):
    assert segura.get(f"/prestamos/{prestamo_id}", headers=lector1).status_code == 404


# ---------- POST /prestamos ----------

def test_solicitud_valida(segura, lector1):
    respuesta = _solicitar(segura, lector1)
    assert respuesta.status_code == 201
    prestamo = respuesta.get_json()
    assert prestamo["usuarioId"] == LECTOR1
    assert prestamo["libroId"] == 2 and prestamo["dias"] == 7
    assert prestamo["estado"] == "PENDIENTE" and prestamo["fechaDevolucion"] is None
    assert prestamo["fechaSolicitud"].endswith("Z")


def test_usuario_id_propio_en_el_cuerpo_se_acepta(segura, lector1):
    assert _solicitar(segura, lector1, usuarioId=LECTOR1).status_code == 201


def test_bola_solicitar_a_nombre_de_otro_403(segura, lector1):
    antes = _total_prestamos()
    assert _solicitar(segura, lector1, usuarioId=LECTOR2).status_code == 403
    assert _total_prestamos() == antes


@pytest.mark.parametrize("cambios", [
    {"dias": -5},
    {"dias": 0},
    {"dias": 16},
    {"dias": 9999},
    {"dias": "abc"},
    {"dias": True},
    {"codigoEstudiante": "'; DROP--"},
    {"codigoEstudiante": ""},
    {"observacion": "x" * 201},
    {"observacion": "nul\x00"},
    {"libroId": "abc"},
    {"libroId": 0},
])
def test_vuln04_datos_invalidos_400(segura, lector1, cambios):
    antes = _total_prestamos()
    assert _solicitar(segura, lector1, **cambios).status_code == 400
    assert _total_prestamos() == antes


def test_vuln04_observacion_gigante_413(segura, lector1):
    assert _solicitar(segura, lector1, observacion="x" * 50_000).status_code == 413


def test_cuerpo_no_json_400(segura, lector1):
    assert segura.post("/prestamos", data="no-json", headers=lector1).status_code == 400


def test_libro_restringido_no_se_presta_a_un_lector(segura, lector1):
    assert _solicitar(segura, lector1, libroId=11).status_code == 404


def test_libro_inexistente_404(segura, lector1):
    assert _solicitar(segura, lector1, libroId=999).status_code == 404


def test_libro_sin_copias_409(segura, lector1):
    _sql("UPDATE libro SET copias_disponibles = 0 WHERE id = 2")
    assert _solicitar(segura, lector1, libroId=2).status_code == 409


def test_maximo_3_prestamos_activos(segura, lector1):
    # lector1 ya tiene 1 préstamo PENDIENTE en la siembra.
    assert _solicitar(segura, lector1, libroId=2).status_code == 201
    assert _solicitar(segura, lector1, libroId=3).status_code == 201
    cuarto = _solicitar(segura, lector1, libroId=5)
    assert cuarto.status_code == 409
    assert "3" in cuarto.get_json()["error"]
    activos = _sql(
        "SELECT count(*) FROM prestamo WHERE usuario_id = %s AND estado IN ('PENDIENTE', 'APROBADO')",
        (LECTOR1,),
    )[0][0]
    assert activos == 3


def test_prestamos_cerrados_no_cuentan_para_el_tope(segura, lector1, biblio):
    _solicitar(segura, lector1, libroId=2)
    _solicitar(segura, lector1, libroId=3)
    assert _solicitar(segura, lector1, libroId=5).status_code == 409
    assert _estado(segura, biblio, 1, "RECHAZADO").status_code == 200
    assert _solicitar(segura, lector1, libroId=5).status_code == 201


def test_el_tope_es_por_usuario(segura, lector1, lector2):
    _solicitar(segura, lector1, libroId=2)
    _solicitar(segura, lector1, libroId=3)
    otro = _solicitar(segura, lector2, libroId=5, codigoEstudiante="E2024002")
    assert otro.status_code == 201
    assert otro.get_json()["usuarioId"] == LECTOR2


# ---------- Funciones del bibliotecario (BFLA) ----------

@pytest.mark.parametrize("ruta", ["/prestamos/pendientes", "/prestamos/aprobados"])
def test_bfla_lector_no_ve_listas_del_bibliotecario(segura, lector1, ruta):
    assert segura.get(ruta, headers=lector1).status_code == 403


def test_bibliotecario_ve_pendientes(segura, biblio):
    datos = segura.get("/prestamos/pendientes", headers=biblio).get_json()
    assert [p["id"] for p in datos] == [1, 2]


@pytest.mark.parametrize("estado", ["APROBADO", "RECHAZADO", "DEVUELTO"])
def test_bfla_lector_no_cambia_estados(segura, lector1, estado):
    assert _estado(segura, lector1, 1, estado).status_code == 403
    assert _sql("SELECT estado FROM prestamo WHERE id = 1")[0][0] == "PENDIENTE"


def test_aprobar_y_devolver(segura, biblio):
    aprobado = _estado(segura, biblio, 1, "APROBADO")
    assert aprobado.status_code == 200
    assert aprobado.get_json()["estado"] == "APROBADO"
    assert aprobado.get_json()["fechaDevolucion"] is None
    assert [p["id"] for p in segura.get("/prestamos/aprobados", headers=biblio).get_json()] == [1]
    assert [p["id"] for p in segura.get("/prestamos/pendientes", headers=biblio).get_json()] == [2]

    devuelto = _estado(segura, biblio, 1, "DEVUELTO")
    assert devuelto.status_code == 200
    assert devuelto.get_json()["fechaDevolucion"].endswith("Z")
    assert segura.get("/prestamos/aprobados", headers=biblio).get_json() == []


@pytest.mark.parametrize("estado", ["PENDIENTE", "aprobado", "HACKEADO", None, 1])
def test_estado_fuera_de_la_allowlist_400(segura, biblio, estado):
    assert _estado(segura, biblio, 1, estado).status_code == 400


@pytest.mark.parametrize("origen, destino", [
    ("PENDIENTE", "DEVUELTO"),
    ("RECHAZADO", "APROBADO"),
    ("DEVUELTO", "APROBADO"),
    ("APROBADO", "RECHAZADO"),
])
def test_transicion_invalida_409(segura, biblio, origen, destino):
    _sql("UPDATE prestamo SET estado = %s WHERE id = 1", (origen,))
    assert _estado(segura, biblio, 1, destino).status_code == 409
    assert _sql("SELECT estado FROM prestamo WHERE id = 1")[0][0] == origen


def test_cambiar_estado_de_inexistente_404(segura, biblio):
    assert _estado(segura, biblio, 999, "APROBADO").status_code == 404


def test_rol_se_lee_de_la_bd_y_no_del_token(segura):
    token_lector = _auth(token_de(segura, "lector1", "lector123"))
    token_biblio = _auth(token_de(segura, "biblio1", "admin123"))
    # Los tokens ya emitidos no cambian, pero el rol se consulta en cada petición.
    _sql("UPDATE usuario SET rol = 'BIBLIOTECARIO' WHERE id = %s", (LECTOR1,))
    _sql("UPDATE usuario SET rol = 'LECTOR' WHERE id = %s", (BIBLIO,))
    assert segura.get("/prestamos/pendientes", headers=token_lector).status_code == 200
    assert segura.get("/prestamos/pendientes", headers=token_biblio).status_code == 403
