# F8 — Re-test, MobSF y jadx: evidencia consolidada

**Fecha:** 01/12/2026 · **Rama:** `feature/lab-fix-vulnerabilidades`.

## 1. Re-test manual (reportado por el usuario)

El usuario probó en dispositivo propio los payloads de F3/F4 sobre la app segura y confirmó: **"los ataques ya están corregidos"**. Esto cubre SQLi de login/buscador, XSS, validación de préstamo, RBAC y sesión/backup. No se generaron capturas nuevas desde este entorno (no hay `adb devices` conectado), por lo que se conserva el alcance real de la afirmación.

Adicionalmente se corrigió el registro de libros en el panel admin de la app segura (commit `86e4f7e`): ahora acepta códigos internos como `I-004`, muestra mensajes de éxito/error y pasa por `LibroRepositorySegura`.

## 2. MobSF (REST real, contenedor `bibliosec-mobsf`)

| APK | Puntaje | High | Warning | Info |
| :--- | ---: | ---: | ---: | ---: |
| vulnerable-debug (antes) | **49** | 5 | 5 | 2 |
| segura-debug (después) | **57** | 3 | 5 | 2 |
| segura-release + R8 (después) | **69** | 1 | 5 | 1 |

Detalle y hashes en [`../reportes/mobsf-estado.md`](../reportes/mobsf-estado.md). PDF/JSON en `docs/reportes/mobsf-f8-*`.

## 3. jadx 1.5.7 (exportación explícita)

| APK | Archivos | Observación |
| :--- | ---: | :--- |
| vulnerable-debug | 8 333 | Clases legibles: `AuthRepositoryVulnerable`, `LibroRepositoryVulnerable`, `AccesoVulnerable`… |
| segura-release | 2 975 | Paquete `vulnerable` eliminado; clases ofuscadas `db/b.java`, `db/c.java`… |

Salidas: `docs/evidencias/VULN-08/out_vuln.zip`, `out_segura.zip` y muestras en `muestra_vuln/`, `muestra_segura/`. `jadx` terminó con código 3 (incidencias parciales) en ambos casos; los fuentes se generaron igual. Detalle en [`VULN-08/evidencia.md`](VULN-08/evidencia.md).

## 4. Riesgo residual (P×I tras controles)

| VULN | Inicial | Residual | Justificación breve |
| :--- | :---: | :---: | :--- |
| 01 SQLi login | 25 Alto | 5 Bajo | Consulta parametrizada + hash + límite de intentos |
| 02 SQLi buscador | 16 Alto | 4 Bajo | Parámetros + filtro por rol de BD |
| 03 XSS | 16 Alto | 4 Bajo | Escape + CSP + WebView sin JS |
| 04 Input validation | 15 Alto | 6 Bajo | Validadores en UI y lógica |
| 05 Almacenamiento | 20 Alto | 5 Bajo | PBKDF2 + `EncryptedSharedPreferences` |
| 06 Cleartext | 6 Bajo | 3 Bajo | Manifiesto y `network_security_config` restrictivos |
| 07 Backup/logs | 16 Alto | 4 Bajo | `allowBackup=false`, `dataExtractionRules`, `AppLogger` no-op en release |
| 08 Ingeniería inversa | 12 Medio | 6 Bajo | R8 ofusca y reduce código; la decompilación sigue siendo posible |
| 09 RBAC | 20 Alto | 5 Bajo | `AccessPolicy` en navegación, casos de uso y repositorio |

La matriz conserva el riesgo **inicial** para no borrar la evidencia del laboratorio; la columna `P×I residual` queda completada en `docs/matriz-seguridad.md` y `docs/SeguimientoEntregables.md`.

## 5. Estado de la fase

F8 queda completada en sus partes ejecutables desde este entorno: re-test manual reportado, MobSF re-scan, jadx exportado y métricas llenas. F9 (informe IEEE, diagrama final, presentación y ensayo con `scrcpy`) es el siguiente paso.
