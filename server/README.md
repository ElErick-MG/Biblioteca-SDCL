# API de BiblioSec (Python + Flask + PostgreSQL)

Un mismo código con dos modos, elegidos con la variable `MODO`:

| Modo | Para qué | Dónde corre |
| --- | --- | --- |
| `segura` | Controles aplicados | Laboratorio local y nube (Render) |
| `vulnerable` | Fallas intencionales marcadas con `# VULN-n` | **Solo localhost o laboratorio** (regla del enunciado) |

## Variables de entorno

| Variable | Obligatoria | Descripción |
| --- | --- | --- |
| `MODO` | No (por defecto `segura`) | `segura` o `vulnerable` |
| `DATABASE_URL` | Sí | `postgresql://usuario:clave@host:5432/base` |
| `JWT_SECRET` | Sí en `segura` | 32 bytes o más. Generar con `python -c "import secrets;print(secrets.token_urlsafe(48))"` |
| `JWT_MINUTOS` | No (30) | Duración del token |
| `MAX_INTENTOS` / `BLOQUEO_SEGUNDOS` | No (5 / 300) | Bloqueo por intentos fallidos |
| `LIMITE_LOGIN` | No (`10 per minute`) | Límite de peticiones a `/auth/login` |
| `DETRAS_DE_PROXY` | No (0) | Poner `1` en Render |

La app no arranca si falta algo crítico. Al arrancar crea las tablas y siembra los datos de ejemplo **solo si la base está vacía**.

## Correr en local

```bash
python -m venv .venv && . .venv/bin/activate      # Windows: .venv\Scripts\activate
pip install -r requirements-dev.txt
export MODO=segura DATABASE_URL=postgresql://postgres@localhost:5432/bibliosec_segura JWT_SECRET=...
gunicorn -w 2 -b 127.0.0.1:8080 wsgi:app
```

## Docker Compose (laboratorio local)

```bash
cd server
cp .env.example .env          # cambiar TODOS los valores (ver comentarios del archivo)
docker compose up --build
curl http://127.0.0.1:8080/health   # {"estado":"ok","modo":"segura"}
curl http://127.0.0.1:8081/health   # {"estado":"ok","modo":"vulnerable"}
```

| Servicio | Puerto en el equipo | Base de datos | Rol de BD |
| --- | --- | --- | --- |
| `db` (postgres:16) | ninguno (red interna sin salida) | `postgres` | superusuario, solo para el script de inicio |
| `api-segura` | `127.0.0.1:8080` | `bibliosec_segura` | `app_segura` (sin superusuario) |
| `api-vulnerable` | `127.0.0.1:8081` | `bibliosec_vulnerable` | `app_vulnerable` (sin superusuario) |

Decisiones de seguridad:

- **La vulnerable solo en localhost**: su puerto se publica en `127.0.0.1`, nunca en `0.0.0.0`. La segura también, porque en la nube corre en Render. Para un teléfono por USB: `adb reverse tcp:8080 tcp:8080` y `adb reverse tcp:8081 tcp:8081`; el emulador llega por `10.0.2.2`.
- **Una base y un rol por API** (`docker/initdb/01-roles-y-bases.sh`): la SQLi de laboratorio queda encerrada en `bibliosec_vulnerable`. Con un rol sin superusuario el payload apilado `x'; COPY (SELECT 1) TO PROGRAM '...'; --` se rechaza con `InsufficientPrivilege` en vez de ejecutar comandos en el contenedor de la BD. Además, `app_vulnerable` no puede conectarse a `bibliosec_segura`.
- **Contenedores endurecidos**: usuario sin root, sistema de archivos de solo lectura, `cap_drop: ALL` y `no-new-privileges`.
- **Secretos fuera del repo**: `.env` está en `.gitignore`; Compose no arranca si falta alguno (`${VAR:?}`).

Para empezar de cero (borra los datos): `docker compose down -v`.

## Tests y SAST

```bash
export TEST_PG_URL=postgresql://postgres@localhost:5432   # servidor PostgreSQL de pruebas
python -m pytest                                          # crea y borra bases test_*
bandit -r bibliosec_api -x bibliosec_api/vulnerable       # código seguro: 0 hallazgos esperados
bandit -r bibliosec_api                                   # laboratorio: debe reportar las SQLi
```

## Usuarios de laboratorio

| Usuario | Contraseña | Rol |
| --- | --- | --- |
| `lector1` | `lector123` | LECTOR |
| `lector2` | `lector456` | LECTOR |
| `biblio1` | `admin123` | BIBLIOTECARIO |

Solo para el laboratorio. Son los mismos datos que tenía la app con SQLite.

## Rutas implementadas (parte 1)

| Ruta | Modo segura | Modo vulnerable |
| --- | --- | --- |
| `GET /health` | Estado y modo | Igual |
| `POST /auth/login` | Consulta parametrizada, PBKDF2, mensaje genérico, bloqueo en BD, límite de peticiones, JWT de 30 min | SQL concatenado (VULN-01), contraseña en la respuesta y en el log, token sin expiración |
| `GET /libros?q=` | Exige token; rol leído de la BD; consulta parametrizada; máximo 60 caracteres | SQL concatenado (VULN-02); rol leído del token sin verificar la firma (VULN-09) |

## Rutas implementadas (parte 2)

En modo segura todas exigen `Authorization: Bearer <token>`. El usuario sale **siempre** del token: si el cliente manda un `usuarioId` (query o cuerpo) distinto, la respuesta es 403. El rol se lee de la BD en cada petición.

| Ruta | Modo segura | Modo vulnerable |
| --- | --- | --- |
| `GET /prestamos?usuarioId=` | Préstamos del usuario del token; `usuarioId` ajeno → 403 (BOLA) | Sin token; devuelve los del `usuarioId` que pida el cliente, y sin él, **todos** (VULN-09 BOLA) |
| `GET /prestamos/{id}` | Solo el dueño o el bibliotecario; si no, 403; inexistente 404 | Cualquiera lee cualquier préstamo (VULN-09 BOLA) |
| `POST /prestamos` | Validadores (`dias` 1–15, `codigoEstudiante` E1234567, `observacion` ≤ 200); libro visible y con copias; **máximo 3 préstamos activos** (409) | Guarda `usuarioId`, `dias`, código y observación tal como llegan (VULN-04, VULN-09); sin tope |
| `GET /prestamos/pendientes` | Solo BIBLIOTECARIO (BFLA → 403) | Sin token ni rol (VULN-09 BFLA) |
| `GET /prestamos/aprobados` | Solo BIBLIOTECARIO | Sin token ni rol (VULN-09 BFLA) |
| `PATCH /prestamos/{id}/estado` | Solo BIBLIOTECARIO; allowlist `APROBADO`/`RECHAZADO`/`DEVUELTO`; transiciones válidas o 409 | Cualquiera cambia cualquier estado, sin validar transición (VULN-09 BFLA, VULN-04) |
| `GET /libros/{id}/resenas` | Comentarios **escapados** como `HtmlSanitizer.kt`; libro restringido = 404 para el lector | Comentarios crudos: XSS almacenado (VULN-03) |
| `POST /libros/{id}/resenas` | Autor del token; comentario obligatorio, ≤ 200, sin caracteres de control | Autor = `usuarioId` del cliente; comentario sin validar ni sanitizar (VULN-03, VULN-09) |

Cuerpos JSON:

```json
POST /prestamos                 {"libroId": 2, "codigoEstudiante": "E2024001", "dias": 7, "observacion": "texto"}
PATCH /prestamos/1/estado       {"estado": "APROBADO"}
POST /libros/1/resenas          {"comentario": "texto"}
```

En modo vulnerable se agrega `"usuarioId"` al cuerpo (lo exige porque confía en él).

Payloads de laboratorio que funcionan en vulnerable y fallan en segura:

```bash
# BOLA: préstamos de lector2 sin token
curl "http://127.0.0.1:8081/prestamos?usuarioId=2"
# BFLA: aprobar sin ser bibliotecario
curl -X PATCH http://127.0.0.1:8081/prestamos/1/estado -H "Content-Type: application/json" -d '{"estado":"APROBADO"}'
# VULN-04: datos inválidos
curl -X POST http://127.0.0.1:8081/prestamos -H "Content-Type: application/json" \
  -d '{"libroId":1,"usuarioId":1,"codigoEstudiante":"","dias":-5,"observacion":"x"}'
# VULN-03: XSS almacenado en reseñas
curl -X POST http://127.0.0.1:8081/libros/1/resenas -H "Content-Type: application/json" \
  -d "{\"usuarioId\":1,\"comentario\":\"<img src=x onerror=alert('XSS')>\"}"
```

## Pruebas

| Archivo | Qué cubre |
| --- | --- |
| `test_comun.py`, `test_segura.py`, `test_vulnerable.py` | Parte 1 (53 tests) |
| `test_prestamos_segura.py`, `test_resenas_segura.py` | Parte 2, re-test: BOLA, BFLA, VULN-03 y VULN-04 fallan |
| `test_prestamos_vulnerable.py`, `test_resenas_vulnerable.py` | Parte 2, explotación: los mismos ataques funcionan |
