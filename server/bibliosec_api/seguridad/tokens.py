"""Tokens de sesión JWT para el modo segura.

Corrige el hallazgo 4 de la auditoría (las sesiones no expiraban): el token
expira a los JWT_MINUTOS y el servidor lo rechaza vencido. El token lleva solo
el id del usuario (`sub`); el rol se lee de la base de datos en cada petición.
"""

import datetime as dt
import uuid

import jwt

ALGORITMO = "HS256"


class TokenInvalido(Exception):
    pass


def emitir(usuario_id, secreto, minutos):
    ahora = dt.datetime.now(dt.timezone.utc)
    expira = ahora + dt.timedelta(minutes=minutos)
    datos = {"sub": str(usuario_id), "iat": ahora, "exp": expira, "jti": uuid.uuid4().hex}
    return jwt.encode(datos, secreto, algorithm=ALGORITMO), expira


def verificar(token, secreto):
    """Devuelve el id del usuario o lanza TokenInvalido.

    Solo se acepta HS256: un token con "alg": "none" u otro algoritmo se rechaza.
    """
    try:
        datos = jwt.decode(
            token,
            secreto,
            algorithms=[ALGORITMO],
            options={"require": ["exp", "iat", "sub"]},
        )
        return int(datos["sub"])
    except (jwt.PyJWTError, ValueError, TypeError) as error:
        raise TokenInvalido() from error
