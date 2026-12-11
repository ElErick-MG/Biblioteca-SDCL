"""Validación de entradas en el servidor (VULN-04).

Mismas reglas que Validators.kt de la app. En la app sirven para la
usabilidad; aquí son el control real, porque una petición puede llegar con
curl o ZAP sin pasar por la app. Cada función devuelve None si el valor es
válido o el mensaje de error.
"""

import re
import unicodedata

_CODIGO_ESTUDIANTE = re.compile(r"E\d{7}", re.ASCII)
_USERNAME = re.compile(r"[a-zA-Z0-9_.]{3,30}", re.ASCII)
# ISBN-10/13 con guiones o espacios, o códigos internos cortos (I-004, LIB-01).
_ISBN = re.compile(r"[A-Za-z0-9][A-Za-z0-9\- ]{3,23}", re.ASCII)


def _tiene_control(texto, permitir_salto=False):
    """Igual que isISOControl() de Kotlin: U+0000–U+001F y U+007F–U+009F."""
    return any(
        unicodedata.category(c) == "Cc" and not (permitir_salto and c == "\n")
        for c in texto
    )


def _entero(valor):
    if isinstance(valor, bool):
        return None
    if isinstance(valor, int):
        return valor
    if isinstance(valor, str):
        try:
            return int(valor.strip())
        except ValueError:
            return None
    return None


def dias(valor):
    n = _entero(valor)
    if n is None:
        return "Días debe ser un número entero"
    if not 1 <= n <= 15:
        return "Días debe estar entre 1 y 15"
    return None


def codigo_estudiante(valor):
    if not isinstance(valor, str) or not _CODIGO_ESTUDIANTE.fullmatch(valor.strip()):
        return "Código inválido (formato E1234567)"
    return None


def observacion(valor):
    if not isinstance(valor, str):
        return "Texto inválido"
    if len(valor) > 200:
        return "Máximo 200 caracteres"
    if _tiene_control(valor, permitir_salto=True):
        return "Caracteres de control no permitidos"
    return None


def comentario(valor):
    """Reseñas: obligatorio y con las mismas reglas que la observación."""
    if not isinstance(valor, str) or not valor.strip():
        return "El comentario es obligatorio"
    return observacion(valor)


def username(valor):
    if not isinstance(valor, str) or not _USERNAME.fullmatch(valor):
        return "Usuario inválido"
    return None


def busqueda(valor):
    """Solo limita longitud y caracteres de control. Las comillas se permiten
    como texto porque la consulta es parametrizada (VULN-02)."""
    if not isinstance(valor, str):
        return "Búsqueda inválida"
    if len(valor) > 60:
        return "Búsqueda demasiado larga"
    if _tiene_control(valor):
        return "Búsqueda inválida"
    return None


def isbn(valor):
    if not isinstance(valor, str):
        return "ISBN inválido"
    limpio = valor.strip()
    if not 4 <= len(limpio) <= 24:
        return "ISBN inválido (4 a 24 caracteres)"
    if not _ISBN.fullmatch(limpio):
        return "ISBN inválido (solo dígitos, guiones y X)"
    if sum(c.isdigit() for c in limpio) < 2:
        return "ISBN inválido (debe tener dígitos)"
    return None


def texto(valor, campo, maximo=120):
    if not isinstance(valor, str) or not valor.strip():
        return f"{campo} es obligatorio"
    if len(valor) > maximo:
        return f"{campo}: máximo {maximo} caracteres"
    if _tiene_control(valor):
        return f"{campo}: caracteres de control no permitidos"
    return None


def copias(valor):
    n = _entero(valor)
    if n is None or not 1 <= n <= 10_000:
        return "Copias debe estar entre 1 y 10000"
    return None


MAX_ID = 2**63 - 1  # BIGINT de PostgreSQL


def identificador(valor):
    """Id numérico positivo, tal como llega en el JSON, la query o la ruta."""
    n = _entero(valor)
    if n is None or not 1 <= n <= MAX_ID:
        return "Identificador inválido"
    return None


ESTADOS_ADMIN = ("APROBADO", "RECHAZADO", "DEVUELTO")


def estado_prestamo(valor):
    """Allowlist de estados que el bibliotecario puede fijar (PENDIENTE no)."""
    if not isinstance(valor, str) or valor not in ESTADOS_ADMIN:
        return "Estado inválido (APROBADO, RECHAZADO o DEVUELTO)"
    return None
