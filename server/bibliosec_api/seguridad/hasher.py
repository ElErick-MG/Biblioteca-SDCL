"""Hash de contraseñas con PBKDF2-HMAC-SHA256 (VULN-05).

Mismo formato y parámetros que PasswordHasher.kt de la app:
"iteraciones:saltBase64:hashBase64", 120 000 iteraciones, salt aleatorio de
16 bytes, clave derivada de 32 bytes y comparación en tiempo constante.
Un hash generado por la app Kotlin se verifica aquí y viceversa.
"""

import base64
import binascii
import hashlib
import hmac
import secrets

ITERACIONES = 120_000
_MAX_ITERACIONES = 10_000_000


def _derivar(password, salt, iteraciones, largo=32):
    return hashlib.pbkdf2_hmac("sha256", password.encode("utf-8"), salt, iteraciones, dklen=largo)


def generar(password):
    salt = secrets.token_bytes(16)
    derivada = _derivar(password, salt, ITERACIONES)
    return f"{ITERACIONES}:{base64.b64encode(salt).decode()}:{base64.b64encode(derivada).decode()}"


def verificar(password, almacenado):
    try:
        iteraciones_txt, salt_b64, hash_b64 = almacenado.split(":")
        iteraciones = int(iteraciones_txt)
        salt = base64.b64decode(salt_b64, validate=True)
        esperado = base64.b64decode(hash_b64, validate=True)
    except (ValueError, binascii.Error, AttributeError):
        return False
    if not 1 <= iteraciones <= _MAX_ITERACIONES or not esperado:
        return False
    return hmac.compare_digest(_derivar(password, salt, iteraciones, len(esperado)), esperado)


# Hash señuelo: cuando el usuario no existe o está bloqueado se verifica contra
# este hash, para que la respuesta tarde lo mismo y no revele qué usuarios existen.
HASH_SENUELO = generar(secrets.token_urlsafe(16))
