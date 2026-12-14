# Arquitectura de la Aplicación — BiblioSec

> **Propósito de este archivo:** responder *cómo está construida la aplicación*.
> **Estado:** arquitectura cliente-servidor implementada (actualizado 14/12/2026).
> **Reglas de trabajo:** [`../AGENTS.md`](../AGENTS.md) · **Requisitos:** [`Requisitos.md`](Requisitos.md) · **API:** [`../server/README.md`](../server/README.md).

---

## 1. Visión

BiblioSec es una app Android (Kotlin Multiplatform + Compose Multiplatform) que consume una API propia en **Python + Flask + PostgreSQL**. El servidor con base de datos es un requisito pedido por el docente.

El elemento central es la **dualidad controlada**: la misma interfaz y el mismo formato JSON se ejecutan contra una variante vulnerable y una segura.

| Lado | Cómo se elige la variante |
| :--- | :--- |
| App | Product flavor `vulnerable` / `segura` (`BuildConfig.SECURE_MODE` y `BuildConfig.API_URL`) |
| Servidor | Variable de entorno `MODO=vulnerable` / `MODO=segura` |

Principios:

- **La API segura no confía en el cliente:** identidad desde el token, rol desde la BD.
- **Un punto de composición** en cada lado (`ServiceLocator` en la app, `create_app` en el servidor).
- **Aislamiento didáctico:** el código vulnerable vive en carpetas `vulnerable` y se marca con `VULN-n`.
- **La vulnerable nunca sale del laboratorio:** solo localhost o red de laboratorio.

---

## 2. Stack

| Componente | Tecnología | Función |
| :--- | :--- | :--- |
| App, lógica y UI (`commonMain`) | Kotlin Multiplatform + Compose | Pantallas, estado, validadores, sanitizador, política de acceso |
| Cliente HTTP | Ktor (`ktor-client-android`) | Consumo de la API |
| Android (`androidMain`) | `WebView`, `EncryptedSharedPreferences` | Comprobante y sesión |
| API | Python 3.12 + Flask, `psycopg` con pool, Flask-Limiter, PyJWT | Autenticación, reglas de negocio y autorización |
| Base de datos | PostgreSQL 16 | Usuarios, libros, préstamos, reseñas |
| CI/CD | GitHub Actions | Pruebas, SAST y APK |
| Auditoría | Semgrep, Detekt, Bandit, MobSF, `jadx`, ADB | SAST y análisis del binario |

---

## 3. Diagrama

```mermaid
flowchart LR
  subgraph App["App Android"]
    UI["Compose UI"] --> ST["AppState + validadores"]
    ST --> API["ApiClient (Ktor)"]
    API --> CV["ClienteVulnerable"]
    API --> CS["ClienteSeguro"]
    CV --> SP["SharedPreferences en claro"]
    CS --> ESP["EncryptedSharedPreferences"]
    UI --> WV["WebView: comprobante / reseñas"]
  end
  subgraph Lab["Servidor (localhost)"]
    AV["API vulnerable :8081"] --> DBV[("PostgreSQL bibliosec_vulnerable")]
    AS["API segura :8080"] --> DBS[("PostgreSQL bibliosec_segura")]
  end
  CV -- HTTP --> AV
  CS -- "HTTPS (HTTP solo local en debug)" --> AS
  subgraph CI["GitHub Actions"]
    SAST["Semgrep"] --> APK["APK"]
    DET["Detekt + tests + JaCoCo"] --> APK
    SRV["pytest + Bandit + Semgrep Python"] --> APK
  end
```

---

## 4. Estructura

```
composeApp/src/
├── commonMain/kotlin/ec/edu/bibliosec/
│   ├── domain/            # Modelos
│   ├── validation/        # Validators.kt
│   ├── security/          # HtmlSanitizer, PasswordHasher, SessionStore, AccessPolicy, AppLogger
│   ├── data/remoto/       # ApiClient, DTOs, mapeo, UiDataSourceApi
│   ├── data/vulnerable/   # ClienteVulnerable, sesión y log inseguros
│   ├── data/segura/       # ClienteSeguro
│   ├── di/                # ServiceLocator
│   └── ui/                # Pantallas; ui/vulnerable y ui/segura
├── androidMain/ · jvmMain/ # implementaciones por plataforma
├── vulnerable/ · segura/ · seguraDebug/  # manifiestos y configuración de red
└── commonTest/ · jvmTest/  # pruebas (jvmTest usa ApiSimulada con MockEngine)

server/
├── bibliosec_api/
│   ├── segura/            # rutas con controles
│   ├── vulnerable/        # rutas con fallas (# VULN-n)
│   ├── seguridad/         # hasher, política, tokens, validadores, sanitizador
│   └── esquema.sql · siembra.py · config.py · db.py
├── tests/                 # pytest contra PostgreSQL real
├── run-local.ps1          # laboratorio sin Docker (Windows)
└── Dockerfile · docker-compose.yml
```

---

## 5. Variantes de build

Product flavors en la dimensión `modo` (no build types), para tener distinto `applicationId`, nombre y manifiesto. Ambas apps se instalan juntas.

| Flavor / tipo | URL por defecto | Regla que aplica la compilación |
| :--- | :--- | :--- |
| `vulnerable` | `http://10.0.2.2:8081` | Solo hosts locales |
| `segura` debug | `http://10.0.2.2:8080` | HTTPS, o HTTP solo local |
| `segura` release | `https://bibliosec-api.onrender.com` (Render) | HTTPS obligatorio |

`release` activa R8 (`isMinifyEnabled`, `isShrinkResources`) como mitigación de VULN-08.

---

## 6. Modelo de datos

Definido en [`../server/bibliosec_api/esquema.sql`](../server/bibliosec_api/esquema.sql): `usuario`, `libro`, `prestamo`, `resena`, con claves foráneas, `UNIQUE` en `username` e `isbn` y `CHECK` en `rol`, `estado` y `restringido`. `usuario` tiene `intentos_fallidos` y `bloqueado_hasta` para el bloqueo de login.

Datos semilla: `lector1`, `lector2`, `biblio1`; 13 libros (3 restringidos), 2 préstamos y 2 reseñas. Contraseñas en texto plano (vulnerable) o PBKDF2 (segura). Cada modo usa su propia base y su propio rol de PostgreSQL sin superusuario.

---

## 7. Controles por vulnerabilidad

| VULN | Variante vulnerable | Control en la variante segura |
| :--- | :--- | :--- |
| 01 SQLi login | SQL concatenado en la API | Consulta parametrizada, PBKDF2, mensaje genérico, bloqueo tras 5 intentos (300 s), límite de peticiones |
| 02 SQLi buscador | SQL concatenado | Parámetros, comodines `LIKE` escapados, longitud máxima, restringidos según rol de la BD |
| 03 XSS | Comentario crudo en `WebView` con JavaScript | Escape en la API y en la app, CSP, `WebView` sin JavaScript |
| 04 Validación | Datos guardados tal como llegan | Validadores en app y API; máximo 3 préstamos activos |
| 05 Almacenamiento | Contraseña en la respuesta y en `SharedPreferences`; JWT sin expiración y secreto débil | PBKDF2 (120 000, salt 16 B); JWT de 30 min; token en `EncryptedSharedPreferences` |
| 06 Tráfico en claro | `usesCleartextTraffic=true` | HTTPS obligatorio en release; HTTP solo local en debug |
| 07 Logs y backup | Credenciales en logcat y en el log del servidor; `allowBackup=true` | `AppLogger` sin datos sensibles; `allowBackup=false` y `dataExtractionRules` |
| 08 Ingeniería inversa | APK sin ofuscar | R8 en release |
| 09 Control de acceso | Rol leído del token sin verificar, BOLA y BFLA | Firma y expiración verificadas, usuario tomado del token, rol leído de la BD |

---

## 8. Flujo principal

1. La pantalla llama a `AppState`, que valida la entrada.
2. `UiDataSourceApi` envía la petición con el token que le da el cliente del flavor.
3. La API autentica, comprueba el permiso (modo segura) y consulta PostgreSQL.
4. La app muestra la respuesta; el comprobante y las reseñas se renderizan según el flavor.

---

## 9. Pruebas y CI/CD

| Suite | Cantidad (14/12/2026) | Comando |
| :--- | :--- | :--- |
| Servidor (`pytest` con PostgreSQL) | 179 | `python -m pytest` en `server/` |
| App JVM | 42 | `./gradlew allTests` |
| App Android (unitarias) | 14 por variante | `./gradlew allTests` |

Cobertura de `validation/` y `security/`: 94,5 % de líneas y 91,0 % de ramas.

`.github/workflows/devsecops.yml` tiene los jobs `sast`, `detekt-and-tests`, `servidor` y `build`. En la rama vulnerable los hallazgos quedan como reporte; en las demás se excluyen las carpetas `vulnerable` y el check debe pasar.

---

## 10. Decisiones (ADR resumidas)

| ID | Decisión | Justificación |
| :--- | :--- | :--- |
| ADR-01 | API propia Flask + PostgreSQL (sustituye a SQLite local) | Requisito del docente; los controles de autorización quedan fuera del alcance del cliente |
| ADR-02 | Un solo código de servidor con `MODO` | Mismo contrato JSON para las dos variantes |
| ADR-03 | Product flavors en la dimensión `modo` | Dos apps que conviven, con distinto manifiesto |
| ADR-04 | PBKDF2WithHmacSHA256 en vez de BCrypt | Sin librerías externas y mismo formato en Kotlin y Python |
| ADR-05 | Escape + CSP + JavaScript deshabilitado | Defensa en profundidad frente a XSS |
| ADR-06 | Ktor con `ktor-client-android` | El motor OkHttp de Ktor 3.6.2 exige `compileSdk 37` y AGP 9.0.1 admite hasta 36 |
| ADR-07 | `run-local.ps1` además de Docker Compose | El equipo de desarrollo no admite Docker Desktop |
| ADR-08 | `.docs/` (ignorado) vs. `docs/` (versionado) | Separar la especificación de entrada de los entregables |
| ADR-09 | R8 solo en release | Mitigar VULN-08 sin estorbar la depuración |
| ADR-10 | AGP 9 con banderas de compatibilidad temporal | KMP y `com.android.application` en el mismo módulo |

---

## 11. Pendiente

- Repetir en dispositivo las evidencias de la app, el re-test manual y MobSF sobre la versión cliente-servidor (`jadx` ya se repitió: `docs/evidencias/VULN-08/api/`).
- La base gratuita de Render (`bibliosec-db`) caduca el 13/01/2027: recrearla antes de la defensa y actualizar `DATABASE_URL` del servicio.
- Firmar la APK segura release para poder instalarla (hoy se genera sin firmar).
