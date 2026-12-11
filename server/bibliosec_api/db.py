"""Pool de conexiones a PostgreSQL.

`conexion()` entrega una conexión del pool: hace commit si el bloque termina
bien y rollback si lanza una excepción.
"""

from contextlib import contextmanager

from flask import current_app
from psycopg.rows import dict_row
from psycopg_pool import ConnectionPool

CLAVE_POOL = "bibliosec_pool"


def crear_pool(url, max_size):
    pool = ConnectionPool(
        url,
        min_size=1,
        max_size=max_size,
        kwargs={"row_factory": dict_row},
        open=True,
    )
    pool.wait(timeout=30)
    return pool


@contextmanager
def conexion():
    pool = current_app.extensions[CLAVE_POOL]
    with pool.connection() as conn:
        yield conn
