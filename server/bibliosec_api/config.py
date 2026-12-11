"""Configuración de la API, leída de variables de entorno.

La aplicación se niega a arrancar si falta algo crítico (fallo seguro):
sin DATABASE_URL, con un MODO desconocido o, en modo segura, con un
JWT_SECRET de menos de 32 bytes.
"""

import os

MODOS = ("segura", "vulnerable")


def cargar(overrides=None):
    cfg = {
        "MODO": os.environ.get("MODO", "segura").strip().lower(),
        "DATABASE_URL": os.environ.get("DATABASE_URL", ""),
        "JWT_SECRET": os.environ.get("JWT_SECRET", ""),
        "JWT_MINUTOS": int(os.environ.get("JWT_MINUTOS", "30")),
        "MAX_INTENTOS": int(os.environ.get("MAX_INTENTOS", "5")),
        "BLOQUEO_SEGUNDOS": int(os.environ.get("BLOQUEO_SEGUNDOS", "300")),
        "LIMITE_LOGIN": os.environ.get("LIMITE_LOGIN", "10 per minute"),
        "DETRAS_DE_PROXY": os.environ.get("DETRAS_DE_PROXY", "0") == "1",
        "POOL_MAX": int(os.environ.get("POOL_MAX", "5")),
    }
    if overrides:
        cfg.update(overrides)
    _validar(cfg)
    return cfg


def _validar(cfg):
    if cfg["MODO"] not in MODOS:
        raise RuntimeError(f"MODO debe ser uno de {MODOS}")
    if not cfg["DATABASE_URL"]:
        raise RuntimeError("Falta DATABASE_URL")
    if cfg["MODO"] == "segura" and len(cfg["JWT_SECRET"].encode("utf-8")) < 32:
        raise RuntimeError("En modo segura, JWT_SECRET debe tener al menos 32 bytes")
