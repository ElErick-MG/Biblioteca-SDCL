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

## Sin Docker (Windows)

Para PCs donde Docker Desktop no se puede instalar (por ejemplo Windows 10 anterior a 22H2). `run-local.ps1` levanta PostgreSQL y las dos APIs con el mismo esquema de roles y bases que Compose. Probado en Windows PowerShell 5.1 partiendo de una carpeta limpia.

**Requisitos (una sola vez)**

| Qué | Cómo |
| --- | --- |
| Python 3.10 o superior | python.org (marcar «Add to PATH»). Si no está en el PATH: `$env:BIBLIOSEC_PYTHON = 'C:\ruta\python.exe'` |
| PostgreSQL 16 | Opción A: ZIP portable «binaries» de EnterpriseDB, descomprimirlo en cualquier carpeta. Opción B: instalador normal. |

El script busca `pg_ctl.exe` en este orden: parámetro `-PgBin`, variable `BIBLIOSEC_PGBIN`, el PATH, `C:\Program Files\PostgreSQL\*\bin` y `<carpeta del repo>\..\tools\pgsql\bin`.

**Uso**

```powershell
cd server
.\run-local.ps1 up                       # 1ª vez: crea .venv, instala dependencias, genera .env con secretos aleatorios, inicializa PostgreSQL y arranca todo
.\run-local.ps1 up -PgBin D:\pgsql\bin   # si PostgreSQL está en otra carpeta
.\run-local.ps1 status
.\run-local.ps1 up -AdbReverse           # además expone 8080/8081 al teléfono por USB
.\run-local.ps1 down                     # apaga APIs y PostgreSQL
.\run-local.ps1 reset                    # apaga y BORRA los datos del laboratorio
```

- `server/.env` **no se sube al repo**: cada persona genera el suyo (el script lo hace solo; `.env.example` documenta las variables si prefieres crearlo a mano).
- Todo escucha en `127.0.0.1` (PostgreSQL 54330, segura 8080, vulnerable 8081). Para atacar desde una VM Kali usa `-HostVulnerable <IP del adaptador host-only>`, nunca `0.0.0.0`.
- Usa el servidor de desarrollo de Flask porque gunicorn no corre en Windows. Es solo para laboratorio.
- Los registros quedan en `server/.local/` (ignorada por git).

**Compilar y probar la app**

| Dónde se prueba | URL que usa la app | Comando |
| --- | --- | --- |
| Emulador | `10.0.2.2:8080` (segura) y `10.0.2.2:8081` (vulnerable); son los valores por defecto | `./gradlew assembleVulnerableDebug assembleSeguraDebug` |
| Teléfono por USB | `127.0.0.1` con `adb reverse` | `./run-local.ps1 up -AdbReverse` y compilar con `-Pbibliosec.apiUrl.seguraDebug=http://127.0.0.1:8080 -Pbibliosec.apiUrl.vulnerable=http://127.0.0.1:8081` |

Si el PC tiene poca RAM, el emulador más estable fue el AVD con imagen AOSP sin Google APIs: `sdkmanager "system-images;android-30;default;x86_64"`, 2 núcleos y 1 GB de RAM.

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

## Despliegue en Render (solo la API segura)

Sirve para que la APK segura *release* funcione en cualquier teléfono, sin la PC encendida. La API vulnerable **nunca** se publica.

1. **Base de datos PostgreSQL** en la nube: una base de Render o de otro proveedor (por ejemplo Aiven). Copiar su URL de conexión con TLS, que suele terminar en `?sslmode=require`. Revisar el límite del plan gratuito del proveedor (algunos borran la base tras un tiempo).
2. En Render: **New → Blueprint**, elegir este repositorio y la rama. Render lee `render.yaml` de la raíz y crea el servicio `bibliosec-api` con `MODO=segura`, `DETRAS_DE_PROXY=1` y un `JWT_SECRET` aleatorio.
3. Pegar la URL de la base en la variable `DATABASE_URL` cuando Render la pida. Al arrancar, la API crea las tablas y siembra los datos.
4. Comprobar: `curl https://<servicio>.onrender.com/health` debe responder `{"estado":"ok","modo":"segura"}`. En el plan gratuito, la primera petición tras un rato sin uso tarda en responder.
5. Compilar la APK segura apuntando a esa URL:
   ```bash
   ./gradlew assembleSeguraRelease -Pbibliosec.apiUrl.segura=https://<servicio>.onrender.com
   ```
   O dejar la URL en `bibliosec.apiUrl.segura` de `gradle.properties`. La compilación rechaza cualquier URL que no sea `https`.

`autoDeploy` está desactivado: cada despliegue se lanza a mano desde el panel de Render.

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
