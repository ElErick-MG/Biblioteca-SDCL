# Imagen única de la API BiblioSec: el modo lo decide la variable MODO.
# La usan docker-compose.yml (laboratorio local) y Render (solo MODO=segura).
FROM python:3.12-slim

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    PIP_NO_CACHE_DIR=1 \
    PIP_DISABLE_PIP_VERSION_CHECK=1

WORKDIR /app

COPY requirements.txt .
RUN pip install -r requirements.txt

COPY wsgi.py .
COPY bibliosec_api ./bibliosec_api

# Sin root dentro del contenedor.
RUN useradd --create-home --uid 10001 bibliosec
USER bibliosec

EXPOSE 8000

HEALTHCHECK --interval=10s --timeout=3s --start-period=20s --retries=5 \
    CMD python -c "import sys, urllib.request; sys.exit(urllib.request.urlopen('http://127.0.0.1:8000/health', timeout=2).status != 200)"

# Un proceso con hilos: el límite de peticiones de Flask-Limiter vive en memoria
# y así se cuenta en un solo lugar. Render inyecta PORT; en local se usa 8000.
CMD ["sh", "-c", "exec gunicorn --workers 1 --threads 4 --worker-tmp-dir /tmp --bind 0.0.0.0:${PORT:-8000} --access-logfile - wsgi:app"]
