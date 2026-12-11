#!/bin/sh
# Se ejecuta una sola vez, cuando el volumen de PostgreSQL está vacío.
#
# Cada API tiene su propia base y su propio rol SIN privilegios de superusuario:
# - una SQL Injection en la API vulnerable queda encerrada en bibliosec_vulnerable;
#   no puede leer la base segura ni usar COPY ... TO PROGRAM (exige superusuario).
# - las contraseñas de los usuarios de laboratorio no se mezclan: la base
#   vulnerable las guarda en texto plano y la segura con PBKDF2.
set -eu

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres \
    -v clave_segura="$SEGURA_DB_PASSWORD" \
    -v clave_vulnerable="$VULNERABLE_DB_PASSWORD" <<'EOSQL'
CREATE ROLE app_segura LOGIN PASSWORD :'clave_segura';
CREATE ROLE app_vulnerable LOGIN PASSWORD :'clave_vulnerable';

CREATE DATABASE bibliosec_segura OWNER app_segura;
CREATE DATABASE bibliosec_vulnerable OWNER app_vulnerable;

-- Nadie más puede conectarse a cada base (por defecto PUBLIC tiene CONNECT).
REVOKE ALL ON DATABASE bibliosec_segura FROM PUBLIC;
REVOKE ALL ON DATABASE bibliosec_vulnerable FROM PUBLIC;
EOSQL
