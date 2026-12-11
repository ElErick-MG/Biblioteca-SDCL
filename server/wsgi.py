"""Punto de entrada para gunicorn:  gunicorn wsgi:app"""

from bibliosec_api import create_app

app = create_app()
