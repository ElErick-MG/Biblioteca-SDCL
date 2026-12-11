"""Crea el esquema y siembra los datos de ejemplo SOLO si la base está vacía.

Corrige el hallazgo 6 de la auditoría: la app móvil borraba todo en cada
arranque (`sembrar()`); aquí los datos persisten entre reinicios. Un candado
consultivo de PostgreSQL evita que dos procesos siembren a la vez.

Los datos son los mismos de DatabaseModule.kt para que las evidencias y los
payloads documentados sigan siendo válidos.
"""

from importlib import resources

from .seguridad import hasher

CLAVE_CANDADO = 20261210

USUARIOS = [
    # username, contraseña, rol, código estudiantil, nombre
    ("lector1", "lector123", "LECTOR", "E2024001", "Ana Lector"),
    ("lector2", "lector456", "LECTOR", "E2024002", "Bruno Lector"),
    ("biblio1", "admin123", "BIBLIOTECARIO", None, "Carla Bibliotecaria"),
]

LIBROS = [
    # isbn, título, autor, categoría, copias, restringido
    ("978-84-01-0001-1", "Clean Code", "Robert C. Martin", "Software", 3, 0),
    ("978-84-01-0002-8", "The Pragmatic Programmer", "Andrew Hunt", "Software", 2, 0),
    ("978-84-01-0003-5", "Design Patterns", "Gamma et al.", "Software", 4, 0),
    ("978-84-01-0004-2", "Introduccion a la BD", "Elmasri", "Datos", 2, 0),
    ("978-84-01-0005-9", "Sistemas Operativos", "Tanenbaum", "Sistemas", 1, 0),
    ("978-84-01-0006-6", "Redes de Computadoras", "Kurose", "Redes", 2, 0),
    ("978-84-01-0007-3", "Algoritmos", "Cormen", "Algoritmia", 3, 0),
    ("978-84-01-0008-0", "Bases de Datos Seguras", "Sandhu", "Seguridad", 2, 0),
    ("978-84-01-0009-7", "Historia de la Biblioteca", "Perez", "Historia", 1, 0),
    ("978-84-01-0010-3", "Estructuras de Datos", "Knuth", "Algoritmia", 2, 0),
    ("I-001", "Manual interno de adquisiciones", "Direccion", "Uso interno", 1, 1),
    ("I-002", "Archivo historico reservado", "Archivo", "Uso interno", 1, 1),
    ("I-003", "Tesis embargada", "Autor anonimo", "Uso interno", 1, 1),
]

PRESTAMOS = [
    # isbn, username, código, días, observación, fecha de solicitud
    ("978-84-01-0001-1", "lector1", "E2024001", 7, "Para el proyecto de seguridad", "2026-11-20T10:00:00Z"),
    ("978-84-01-0004-2", "lector2", "E2024002", 15, "Consulta de examen", "2026-11-21T11:30:00Z"),
]

RESENAS = [
    # isbn, username, comentario, fecha
    ("978-84-01-0001-1", "lector1", "Excelente guia de buenas practicas.", "2026-11-22T09:15:00Z"),
    ("978-84-01-0001-1", "lector2", "Muy util para el laboratorio.", "2026-11-22T10:05:00Z"),
]


def _esquema():
    return resources.files(__package__).joinpath("esquema.sql").read_text(encoding="utf-8")


def inicializar(pool, hashear_claves):
    """Aplica el esquema y siembra si no hay usuarios. Devuelve True si sembró.

    Todo ocurre en una transacción con el candado tomado: si varios procesos
    arrancan a la vez sobre una BD vacía, dos CREATE TABLE IF NOT EXISTS
    simultáneos no chocan.
    """
    with pool.connection() as conn:
        conn.execute("SELECT pg_advisory_xact_lock(%s)", (CLAVE_CANDADO,))
        conn.execute(_esquema())
        total = conn.execute("SELECT count(*) AS n FROM usuario").fetchone()["n"]
        if total:
            return False

        ids_usuario = {}
        for username, clave, rol, codigo, nombre in USUARIOS:
            guardada = hasher.generar(clave) if hashear_claves else clave
            fila = conn.execute(
                "INSERT INTO usuario (username, password, rol, codigo_estudiante, nombre_completo) "
                "VALUES (%s, %s, %s, %s, %s) RETURNING id",
                (username, guardada, rol, codigo, nombre),
            ).fetchone()
            ids_usuario[username] = fila["id"]

        ids_libro = {}
        for isbn, titulo, autor, categoria, copias, restringido in LIBROS:
            fila = conn.execute(
                "INSERT INTO libro (isbn, titulo, autor, categoria, copias_disponibles, restringido) "
                "VALUES (%s, %s, %s, %s, %s, %s) RETURNING id",
                (isbn, titulo, autor, categoria, copias, restringido),
            ).fetchone()
            ids_libro[isbn] = fila["id"]

        for isbn, username, codigo, dias, observacion, fecha in PRESTAMOS:
            conn.execute(
                "INSERT INTO prestamo (libro_id, usuario_id, codigo_estudiante, dias, observacion, fecha_solicitud) "
                "VALUES (%s, %s, %s, %s, %s, %s)",
                (ids_libro[isbn], ids_usuario[username], codigo, dias, observacion, fecha),
            )

        for isbn, username, comentario, fecha in RESENAS:
            conn.execute(
                "INSERT INTO resena (libro_id, usuario_id, comentario, fecha) VALUES (%s, %s, %s, %s)",
                (ids_libro[isbn], ids_usuario[username], comentario, fecha),
            )
        return True
