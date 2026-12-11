"""Extensiones de Flask compartidas."""

from flask_limiter import Limiter
from flask_limiter.util import get_remote_address

# Límite de peticiones (API4:2023). Se aplica solo a /auth/login en modo segura.
# El almacenamiento en memoria basta para una instancia; con varias réplicas
# habría que usar Redis.
limiter = Limiter(key_func=get_remote_address, storage_uri="memory://", default_limits=[])
