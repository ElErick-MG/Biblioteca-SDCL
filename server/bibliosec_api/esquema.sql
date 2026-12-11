-- Esquema de BiblioSec en PostgreSQL. Es el mismo modelo de Biblioteca.sq,
-- con nombres en snake_case y dos columnas nuevas para el bloqueo por intentos.
-- Es idempotente: se puede ejecutar en cada arranque sin borrar datos.

CREATE TABLE IF NOT EXISTS usuario (
    id                BIGSERIAL PRIMARY KEY,
    username          TEXT NOT NULL UNIQUE,
    password          TEXT NOT NULL,          -- vulnerable: texto plano | segura: "iter:saltB64:hashB64"
    rol               TEXT NOT NULL CHECK (rol IN ('LECTOR', 'BIBLIOTECARIO')),
    codigo_estudiante TEXT,
    nombre_completo   TEXT NOT NULL,
    intentos_fallidos INTEGER NOT NULL DEFAULT 0,
    bloqueado_hasta   TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS libro (
    id                 BIGSERIAL PRIMARY KEY,
    isbn               TEXT NOT NULL UNIQUE,
    titulo             TEXT NOT NULL,
    autor              TEXT NOT NULL,
    categoria          TEXT NOT NULL,
    copias_disponibles INTEGER NOT NULL DEFAULT 1,
    -- Entero 0/1, igual que en SQLite, para que los payloads documentados
    -- (por ejemplo  %' OR restringido=1 --) sigan funcionando.
    restringido        INTEGER NOT NULL DEFAULT 0 CHECK (restringido IN (0, 1))
);

CREATE TABLE IF NOT EXISTS prestamo (
    id                BIGSERIAL PRIMARY KEY,
    libro_id          BIGINT NOT NULL REFERENCES libro (id),
    usuario_id        BIGINT NOT NULL REFERENCES usuario (id),
    codigo_estudiante TEXT NOT NULL,
    dias              INTEGER NOT NULL,
    observacion       TEXT,
    estado            TEXT NOT NULL DEFAULT 'PENDIENTE'
        CHECK (estado IN ('PENDIENTE', 'APROBADO', 'RECHAZADO', 'DEVUELTO')),
    fecha_solicitud   TIMESTAMPTZ NOT NULL DEFAULT now(),
    fecha_devolucion  TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS resena (
    id         BIGSERIAL PRIMARY KEY,
    libro_id   BIGINT NOT NULL REFERENCES libro (id),
    usuario_id BIGINT NOT NULL REFERENCES usuario (id),
    comentario TEXT NOT NULL,
    fecha      TIMESTAMPTZ NOT NULL DEFAULT now()
);
