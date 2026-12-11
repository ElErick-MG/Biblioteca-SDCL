"""Modo VULNERABLE, parte 4: los mismos ataques sobre detalle y alta de libros funcionan."""

from .conftest import BASES, consultar


def test_bola_detalle_de_restringido_sin_token(vulnerable):
    """VULN-09: basta cambiar el id en la URL para leer un libro restringido."""
    respuesta = vulnerable.get("/libros/11")
    assert respuesta.status_code == 200
    assert respuesta.get_json()["restringido"] is True


def test_detalle_inexistente_404(vulnerable):
    assert vulnerable.get("/libros/999").status_code == 404


def test_bfla_y_vuln04_alta_sin_token_con_datos_invalidos(vulnerable):
    """VULN-09 (BFLA) + VULN-04: sin token y con copias negativas, se guarda igual."""
    respuesta = vulnerable.post(
        "/libros",
        json={"isbn": "' OR 1=1 --", "titulo": "", "autor": "x", "categoria": "y", "copiasDisponibles": -5},
    )
    assert respuesta.status_code == 201
    libro = respuesta.get_json()
    assert libro["copiasDisponibles"] == -5
    fila = consultar(BASES["vulnerable"], "SELECT isbn, copias_disponibles FROM libro WHERE id = %s", (libro["id"],))
    assert fila == [("' OR 1=1 --", -5)]


def test_isbn_repetido_filtra_el_error_de_la_bd(vulnerable):
    """CWE-209: el duplicado devuelve el mensaje interno de PostgreSQL."""
    cuerpo = {"isbn": "DUP-01", "titulo": "t", "autor": "a", "categoria": "c", "copiasDisponibles": 1}
    assert vulnerable.post("/libros", json=cuerpo).status_code == 201
    respuesta = vulnerable.post("/libros", json=cuerpo)
    assert respuesta.status_code == 500
    assert "libro_isbn_key" in respuesta.get_json()["error"]
