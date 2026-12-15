# Seguimiento de Entregables y Matriz de Seguridad — Documento vivo

> **Propósito:** concentrar en un solo lugar el avance de la **matriz de seguridad** y de **todos los entregables exigidos por la rúbrica**, para ir alimentándolos fase por fase sin perder trazabilidad.
> **Estado verificado:** 14/12/2026 — ver el aviso siguiente.
> **Reglas de trabajo:** [`../AGENTS.md`](../AGENTS.md) · **Contexto:** [`ContextoProyecto.md`](ContextoProyecto.md) · **Requisitos:** [`Requisitos.md`](Requisitos.md) · **Arquitectura:** [`Arquitectura.md`](Arquitectura.md) · **Especificación maestra:** `.docs/sistemaBiblioteca.md`.

---

> ⚠️ **14/12/2026:** la app pasó a consumir una API (Flask + PostgreSQL). Las evidencias, el re-test manual, MobSF y `jadx` marcados ✅ en este documento se obtuvieron sobre la versión anterior con BD local y **deben repetirse**. Ya repetidos sin dispositivo: ataques a la API ([`evidencias/api/`](evidencias/api/README.md)) y `jadx` ([`evidencias/VULN-08/api/`](evidencias/VULN-08/api/README.md)).

---

## 0. Cómo alimentar este documento (protocolo para agentes)

1. **Después de cada fase o de cada trabajo sobre una VULN**, actualiza: la fila correspondiente de la matriz (§3), el índice de evidencias (§4), el checklist de entregables (§2), la tabla de métricas (§5) y el registro de cambios (§7).
2. **Estado de la matriz:** `⬜ Pendiente` → `🟨 En progreso` → `✅ Verificado`. **Nunca marcar ✅ sin evidencia real** guardada en `docs/evidencias/VULN-0X/` o `docs/reportes/`.
3. **Cada fila de la matriz debe mantenerse trazable:** Activo → Amenaza → Vulnerabilidad → Riesgo → Control → Contingencia → Evidencia. Si cambias un valor (P, I, control), anótalo en §7 con la razón.
4. **Riesgo inicial vs. residual:** la columna `P×I` es el riesgo *antes* del control; `P×I residual` se calcula después de aplicar la mitigación y se completa en F8. Clasificación: Bajo 1-6 · Medio 7-14 · Alto 15-25.
5. **Cuando llegue F4**, exporta la sección §3 a `docs/matriz-seguridad.md` (entregable formal de la rúbrica). Este archivo sigue siendo el tablero de control.
6. **Cuando llegue F9**, las secciones §3, §5 y §6 alimentan el informe IEEE: matriz (sección 6), pentesting y resultados (7), mitigación y re-test (8), métricas (10).
7. **No inventes resultados.** Si un dato aún no se midió, déjalo como `Sin medir` o `—`.
8. Todo lo que se escriba aquí debe poder verificarse con un comando, una captura, un log o un reporte almacenado.

**Leyenda:** ⬜ Pendiente · 🟨 En progreso · ✅ Verificado · ⛔ Bloqueado

---

## 1. Mapa rúbrica → entregables (10,0 puntos)

| # | Criterio de la rúbrica | Puntos | Dónde se demuestra (evidencia) | Entregable / archivo | Fase | Estado |
| :-: | :--- | :---: | :--- | :--- | :--- | :--- |
| 1 | Análisis de activos, amenazas, vulnerabilidades, riesgos y matriz | **2,0** | Inventario A1–A8 (§3.1), STRIDE, CWE/OWASP, P×I, matriz ampliada | `docs/matriz-seguridad.md` (desde §3 de este archivo) | F4 | ✅ |
| 2 | Pentesting controlado (SQLi, XSS, Input Validation y controles móviles) | **2,0** | Payloads ejecutados y capturados por VULN | `docs/evidencias/VULN-01 … VULN-09/`, `F8-retest.md` | F4/F8 | ✅ (9/9 verificados; re-test manual confirmado por el usuario; `jadx` exportado. Sin capturas nuevas desde este entorno) |
| 3 | Diseño/arquitectura y aplicación de controles | **1,5** | `commonMain`, `AccessPolicy`, flavors, repositorios seguros, diagrama | `docs/Arquitectura.md` + código + diagrama Mermaid | F1/F2/F5 | 🟨 (controles aplicados en F5; diagrama pendiente de incluir en el informe F9) |
| 4 | Corrección, mitigación, contingencia y re-test | **1,5** | Columna *Contingencia* (§3) + re-test manual y automatizado | §3, §4 y §6, `docs/evidencias/F8-retest.md` | F5/F6/F8 | ✅ (mitigación + re-test automático en F5/F6 + re-test manual confirmado en F8) |
| 5 | Reporte de análisis de seguridad (SAST/DAST) | **1,0** | Semgrep + Detekt + MobSF, comparativo antes/después | `docs/reportes/` | F4/F7/F8 | ✅ (Semgrep 7→0 en fix, Detekt 11→10, MobSF 49→57→69; jadx comparativo) |
| 6 | Pipeline CI/CD básico | **1,0** | `devsecops.yml`: rojo en la rama vulnerable, verde en `main`/fix; APK descargable | `.github/workflows/devsecops.yml` + runs #2/#3 y artefactos | F7 | ✅ (run #2 `success`, SAST run #3 `failure`, APK descargable) |
| 7 | Informe IEEE, presentación y defensa | **1,0** | Informe PDF con 11 secciones + demo en vivo <12 min con `scrcpy` | `docs/informe-ieee/` + presentación + guion (§6) | F9 | 🟨 (fuente LaTeX lista; PDF y ensayo pendientes) |

> **Nota:** las VULN-01…08 cubren las 7 vulnerabilidades exigidas (SQLi dividida en login y búsqueda); VULN-09 es bonus.

---

## 2. Checklist maestro de entregables

| ID | Entregable | Archivo / ubicación | Criterio de aceptación | Fase | Estado | Última actualización |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| E-01 | Repositorio con código e historial de correcciones | GitHub (`feature/lab-vulnerabilidades`, `feature/lab-fix-vulnerabilidades`, `main`) | Ambas ramas, commits convencionales, PR por VULN, tags `v0.1-vulnerable` / `v1.0-segura` | F0/F7 | ⬜ | — |
| E-02 | Diagrama de arquitectura / topología | `docs/Arquitectura.md` §3 + `docs/arquitectura.md` | Mermaid adaptado al flujo local y CI/CD, incluido en el informe | F1/F9 | 🟨 | 24/11/2026 (diagrama listo en Arquitectura.md §3; falta incluirlo en el informe F9) |
| E-03 | Matriz de seguridad completa | `docs/matriz-seguridad.md` | Columnas completas, 9 filas, trazabilidad y riesgo inicial/residual | F4/F8 | ✅ | 01/12/2026 (9 filas con riesgo residual 3–6 Bajo) |
| E-04 | Evidencias de explotación, mitigación y re-test | `docs/evidencias/VULN-0X/`, `F8-retest.md` | 4 artefactos por VULN + antes/después (ver §4) | F4/F8 | ✅ | 01/12/2026 (9/9 con mitigación y re-test automático; re-test manual reportado; sin capturas nuevas desde este entorno) |
| E-05 | Reportes SAST/DAST antes y después | `docs/reportes/` | `semgrep.sarif`, `detekt.html`, `mobsf.pdf`, `jacoco.xml` Comparativa vulnerable vs. segura | F4/F6/F7/F8 | ✅ | 01/12/2026 (Semgrep 7→0 en fix, Detekt 11→10, MobSF 49→57→69 + release, JaCoCo 100 % líneas, jadx comparativo) |
| E-06 | Pipeline CI/CD funcionando | `.github/workflows/devsecops.yml` | Rojo en `feature/lab-vulnerabilidades`, verde en `main`/`feature/lab-fix-vulnerabilidades`; APK descargable | F7 | ✅ | 01/12/2026 (run #2 `success` con `apks`/`reports`/`semgrep-report`; run #3 SAST `failure` con reporte publicado) |
| E-07 | Demo en vivo con ambas apps | Dispositivo + `scrcpy` | 8 pasos del guion (§6), <12 min, ambas apps instaladas | F9 | ⬜ | — |
| E-08 | Informe técnico IEEE | `docs/informe-ieee/` + PDF | 11 secciones + referencias; incluye matriz, diagrama y métricas | F9 | 🟨 | 01/12/2026 (`informe.tex` con IEEEtran, 16 referencias y diagrama TikZ; sin PDF porque no hay TeX instalado) |
| E-09 | README con credenciales de demo | `README.md` | Usuarios/contraseñas documentados y marcados **solo laboratorio** | F0 | ✅ | 24/11/2026 |
| E-10 | Documentación de onboarding para agentes | `AGENTS.md`, `docs/ContextoProyecto.md`, `docs/Requisitos.md`, `docs/Arquitectura.md`, este archivo | Cuatro preguntas respondidas: cómo trabajar, dónde estamos, qué cumplir, cómo se construye | — | ✅ | 24/11/2026 |

---

## 3. Matriz de seguridad (borrador vivo → exportar a `docs/matriz-seguridad.md` en F4)

> **Estado F8 (actualizado 01/12/2026):** las 9 VULN en ✅ *Verificado*. Re-test manual reportado por el usuario; MobSF re-scan 49 (vulnerable debug) → 57 (segura debug) → 69 (segura release con R8); `jadx 1.5.7` exportado con `out_vuln.zip`/`out_segura.zip`. Matriz formal en [`matriz-seguridad.md`](matriz-seguridad.md), con riesgo residual completado. Evidencia consolidada en [`evidencias/F8-retest.md`](evidencias/F8-retest.md). No hay capturas nuevas desde este entorno (sin `adb devices`).

**Columnas obligatorias:** Activo · Amenaza (STRIDE) · Vulnerabilidad (CWE / OWASP Mobile) · Probabilidad (1-5) · Impacto (1-5) · Riesgo P×I · Control / Mitigación · Contingencia · Responsable · Estado · Evidencia.

| # | Activo | Amenaza (STRIDE) | Vulnerabilidad | P | I | Riesgo | Control / Mitigación | Contingencia | Responsable | P×I residual | Estado | Evidencia |
| :-: | :--- | :--- | :--- | :-: | :-: | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | A1/A2 SQLite, credenciales | Spoofing, Elevation of Privilege | **SQLi en login** (CWE-89; M4/M7) · VULN-01 | 5 | 5 | **25 Alto** | Consultas parametrizadas (`WHERE username = ?`) + verificación de hash en código; error genérico; límite de intentos | Invalidar sesiones, restaurar BD desde copia, forzar cambio de contraseñas, parche inmediato | Por asignar | 5 Bajo | ✅ | `VULN-01/` |
| 2 | A4 Libros restringidos | Information Disclosure | **SQLi en buscador** (CWE-89): `%' OR restringido=1 --`, `UNION SELECT` · VULN-02 | 4 | 4 | **16 Alto** | Query parametrizada + filtro `restringido = 0` por rol en repositorio; longitud ≤ 60 | Auditar accesos, rotar/reclasificar libros expuestos, parche | Por asignar | 4 Bajo | ✅ | `VULN-02/` |
| 3 | A7 `WebView` | Tampering, Information Disclosure | **XSS** en comprobante y reseñas (CWE-79) · VULN-03 | 4 | 4 | **16 Alto** | `HtmlSanitizer.escape()` + `javaScriptEnabled=false` + CSP `default-src 'none'` | Purgar registros contaminados, eliminar reseñas maliciosas, parche | Por asignar | 4 Bajo | ✅ | `VULN-03/` |
| 4 | A5 Préstamos | Tampering, Denial of Service | **Input Validation** deficiente (CWE-20) · VULN-04 | 5 | 3 | **15 Alto** | Validadores allowlist/rangos en `commonMain` + validación duplicada en casos de uso y repositorio + tests (sin `CHECK` en BD para no romper la demo vulnerable) | Revertir registros inválidos, reglas de integridad en BD | Por asignar | 6 Bajo | ✅ | `VULN-04/` |
| 5 | A2/A3 Credenciales y sesión | Information Disclosure | **Almacenamiento inseguro** (CWE-256/312; M9) · VULN-05 | 4 | 5 | **20 Alto** | PBKDF2/SHA-256 + salt; `EncryptedSharedPreferences` (Keystore) | Forzar reset masivo de contraseñas y cierre de sesiones | Por asignar | 5 Bajo | ✅ | `VULN-05/` |
| 6 | A1 Comunicaciones | Information Disclosure (MitM) | **Cleartext traffic** (CWE-319; M5) · VULN-06 | 2 | 3 | **6 Bajo** | `usesCleartextTraffic="false"` + `network_security_config` | Bloquear dominios, rotar secretos expuestos | Por asignar | 3 Bajo | ✅ | `VULN-06/` |
| 7 | A1/A3 Datos locales y logs | Information Disclosure | **Backup habilitado + logs sensibles** (CWE-532/921; M9) · VULN-07 | 4 | 4 | **16 Alto** | `allowBackup="false"` + `dataExtractionRules` + eliminar logs en release (`AppLogger`) | Revocar credenciales filtradas, depurar logs | Por asignar | 4 Bajo | ✅ | `VULN-07/` |
| 8 | A8 `.apk` | Information Disclosure, Tampering | **Ingeniería inversa** sin ofuscación (CWE-693; M7) · VULN-08 | 4 | 3 | **12 Medio** | R8/ProGuard (`isMinifyEnabled`, `isShrinkResources`) | Rotar constantes/claves expuestas y republicar build | Por asignar | 6 Bajo | ✅ | `VULN-08/` |
| 9 | A6 Panel admin | Elevation of Privilege | **Control de acceso roto** (CWE-862/285; M3) · VULN-09 *(bonus)* | 4 | 5 | **20 Alto** | `AccessPolicy` + RBAC en UI **y** repositorio/casos de uso; rol leído de BD | Auditar acciones administrativas, revertir aprobaciones indebidas | Por asignar | 5 Bajo | ✅ | `VULN-09/` |

### 3.1 Inventario de activos (A1–A8)

| ID | Activo | Tipo | Valor C/I/D |
| :--- | :--- | :--- | :--- |
| A1 | Base de datos SQLite local (`biblioteca.db`) | Datos | Alta / Alta / Media |
| A2 | Credenciales de usuarios (contraseñas) | Datos | Alta / Alta / Media |
| A3 | Sesión del usuario (token / preferencias) | Datos | Alta / Alta / Baja |
| A4 | Catálogo de libros restringidos | Información | Alta / Media / Baja |
| A5 | Registros de préstamos (datos personales + código de estudiante) | Datos personales | Alta / Alta / Media |
| A6 | Panel de administración y sus funciones | Funcionalidad | Alta / Alta / Media |
| A7 | Comprobante / reseñas renderizados en `WebView` | Componente | Media / Alta / Baja |
| A8 | Código fuente y binario `.apk` | Software | Media / Alta / Media |

### 3.2 Ciclo metodológico por hallazgo (obligatorio)

`Identificar activos → Identificar amenazas → Detectar vulnerabilidades → Valorar riesgos → Proponer controles → Definir contingencia`

Antes de marcar una fila en ✅, verifica que las 6 etapas estén documentadas en la evidencia de esa VULN.

---

## 4. Índice de evidencias por VULN (4 artefactos obligatorios)

Ruta base: `docs/evidencias/VULN-XX/`. Nombres de archivo sugeridos (ajustar según el artefacto real).

| VULN | (a) Código vulnerable | (b) Payload / explotación | (c) Implementación segura | (d) Re-test manual + automático | Estado |
| :--- | :--- | :--- | :--- | :--- | :--- |
| VULN-01 | ✅ `evidencia.md` + código marcado | ✅ `' OR '1'='1' --` (test JVM) | ✅ `mitigacion.md` + `AuthRepositorySegura` | ✅ auto + manual confirmado | ✅ |
| VULN-02 | ✅ `evidencia.md` + código marcado | ✅ `%' OR restringido=1 --` (test JVM) | ✅ `mitigacion.md` + `LibroRepositorySegura` | ✅ auto + manual confirmado | ✅ |
| VULN-03 | ✅ `evidencia.md` + código marcado | ✅ `<img src=x onerror=...>` (test JVM) | ✅ `mitigacion.md` + `ComprobanteHtmlSegura` + WebView segura | ✅ auto + manual confirmado | ✅ |
| VULN-04 | ✅ `evidencia.md` + código marcado | ✅ días `-5`, obs. 50 000 chars | ✅ `mitigacion.md` + `Validators` | ✅ auto + manual confirmado | ✅ |
| VULN-05 | ✅ `evidencia.md` + código marcado | ✅ sesión en plano (test JVM); ADB no ejecutado aquí | ✅ `mitigacion.md` + PBKDF2 + `EncryptedSharedPreferences` | ✅ auto + manual confirmado (sin volcado ADB) | ✅ |
| VULN-06 | ✅ `evidencia.md` + manifiesto | ✅ `allowBackup/usesCleartextTraffic` en APK + MobSF high | ✅ `mitigacion.md` + manifiesto segura fusionado | ✅ manifiesto + MobSF F8 | ✅ |
| VULN-07 | ✅ `evidencia.md` + manifiesto/log | ✅ MobSF: `allowBackup=true` (warning) + log info | ✅ `mitigacion.md` + `AppLogger` + `dataExtractionRules` | ✅ manifiesto + MobSF F8 (sin logcat ADB) | ✅ |
| VULN-08 | ✅ `evidencia.md` (APK debug) | ✅ `jadx` exportado + MobSF release | ✅ `mitigacion.md` + R8 release (1 336 177 bytes) | ✅ `out_vuln.zip` vs `out_segura.zip` | ✅ |
| VULN-09 | ✅ `evidencia.md` + código marcado | ✅ `puedeVerAdmin(null)` (test JVM) | ✅ `mitigacion.md` + `AccessPolicy` en 3 capas | ✅ auto + manual confirmado | ✅ |

> Cada carpeta debe contener además capturas, logs, los comandos usados y la salida de las herramientas. Los reportes globales van en `docs/reportes/`.

---

## 5. Métricas para el informe IEEE (completar con datos reales)

| Métrica | Antes (`feature/lab-vulnerabilidades`) | Después (`main` / `feature/lab-fix-vulnerabilidades`) | Fuente | Estado |
| :--- | :--- | :--- | :--- | :--- |
| Nº de hallazgos por severidad (crítico/alto/medio/bajo) | 4 ERROR + 3 WARNING (Semgrep); 11 issues (Detekt) | 10 issues (Detekt, preexistentes); Semgrep **0** en rama fix y **7** en rama vulnerable (CI) | Semgrep + Detekt | ✅ |
| Hallazgos Semgrep | **7** (4 SQLi, 1 WebView JS, 1 log sensible, 1 SharedPrefs password) | **0** en `feature/lab-fix-vulnerabilidades` (run #2, `--exclude vulnerable`); 7 en vulnerable | `docs/reportes/semgrep-ci-*.sarif`, `docs/evidencias/F7-pipeline.md` | ✅ |
| Hallazgos Detekt | **11** (VariableNaming, MaxLineLength, ReturnCount) | **10** (los mismos; sin regresión en F5/F6/F8) | `docs/reportes/detekt.html`, `detekt.sarif` | ✅ |
| Puntaje de seguridad MobSF | **49/100** (vulnerable debug: 5 high, 5 warning, 2 info) | **57/100** (segura debug) → **69/100** (segura release con R8, 1 high) | `docs/reportes/mobsf-estado.md`, `mobsf-f8-*.pdf`/`-scan.json` | ✅ (re-run F8) |
| Cobertura de tests (`validation/` + `security/`) | 17 tests en verde al iniciar F5; 42 al cerrar F5 | **100 % líneas (99/99)** y **93,7 % ramas (59/63)** tras la corrección del registro (objetivo ≥80 % superado) | `./gradlew jacocoJvmTestReport`, `docs/reportes/jacoco.xml`, `docs/evidencias/F6-pruebas.md` | ✅ |
| Nº de tests automatizados | 17 (F4/F5 inicial) | **50** en `jvmTest` + 14 por variante Android (mismas suites `commonTest`), 0 fallos | `docs/evidencias/F6-pruebas.md` | ✅ |
| Estado del pipeline | No creado antes de F7 | Run #2 `success` (fix) · SAST run #3 `failure` (vulnerable) | `docs/evidencias/F7-pipeline.md`, runs `46704950293` / `46706273573` | ✅ |
| Tiempo de ejecución del pipeline | Sin medir | **7 min 36 s** (run #2, 17:35:36Z → 17:43:12Z) | GitHub Actions | ✅ |
| Riesgo residual por VULN (P×I tras control) | — (F4 solo riesgo inicial) | Completado: 3–6 (**Bajo**) en las 9 VULN | `docs/matriz-seguridad.md`, `docs/evidencias/F8-retest.md` | ✅ |

---

## 6. Guion de demostración en vivo (≈10–12 min) — checklist

| # | Paso | Tiempo | Estado |
| :-: | :--- | :---: | :--- |
| 1 | Pipeline: rojo en `feature/lab-vulnerabilidades`, verde en `main` y `feature/lab-fix-vulnerabilidades` | 1 min | ⬜ |
| 2 | App VULN → SQLi login (`' OR '1'='1' --`) → entra como bibliotecario | 1 min | ⬜ |
| 3 | Buscador con `%' OR restringido=1 --` → libros restringidos | 1 min | ⬜ |
| 4 | Préstamo con días `-5`/`9999`; observación con `<img onerror>` → `alert` | 2 min | ⬜ |
| 5 | `adb logcat` (contraseña visible) + extracción de prefs/BD | 2 min | ⬜ |
| 6 | Lector accediendo al panel admin (si aplica) | 1 min | ⬜ |
| 7 | App SEGURA → repetir los mismos ataques → bloqueados | 3 min | ⬜ |
| 8 | `jadx` ofuscado vs. no ofuscado y puntaje MobSF | 1 min | ⬜ |

---

## 7. Registro de actualizaciones (append-only)

| Fecha | Fase | Qué se actualizó | Archivos tocados | Por quién |
| :--- | :--- | :--- | :--- | :--- |
| 24/11/2026 | — | Creación del documento vivo: mapa rúbrica→entregables, checklist E-01…E-10, matriz borrador VULN-01…09, inventario A1–A8, índice de evidencias, métricas y guion de demo. Todo en estado ⬜ salvo E-10. | `docs/SeguimientoEntregables.md` | Agente de IA |
| 24/11/2026 | F0 | Setup completado y verificado: proyecto KMP, wrapper Gradle 9.5.0, `libs.versions.toml`, SQLDelight configurado, flavors `vulnerable`/`segura`, `MainActivity`, `App` mínima, `.gitignore`, `local.properties` y README con credenciales de demo. `assembleVulnerableDebug assembleSeguraDebug` en verde; APKs con `applicationId` `ec.edu.bibliosec.vulnerable` / `.segura`, labels y `SECURE_MODE` correctos. E-09 ✅, E-02 🟨. | `settings.gradle.kts`, `build.gradle.kts`, `gradle/`, `gradlew`, `composeApp/`, `.gitignore`, `README.md`, `AGENTS.md`, `docs/*` | Agente de IA |
| 24/11/2026 | F1 | Dominio y BD completados y verificados: modelos, `Biblioteca.sq` (4 tablas + consultas parametrizadas + helpers de seed), `DriverFactory` y `PasswordHasher` expect/actual (Android + JVM), `BuildConfigProvider`, seed de 3 usuarios / 13 libros (3 restringidos) / 2 préstamos / 2 reseñas, interfaces de repositorio y `ServiceLocator`. `assembleVulnerableDebug assembleSeguraDebug` y `allTests` en verde (4 tests: seed, filtro de restringidos y hashing PBKDF2). Matriz sin cambios aún: las VULN se implementan en F3/F5. | `composeApp/src/commonMain/**`, `composeApp/src/androidMain/**`, `composeApp/src/jvmMain/**`, `composeApp/src/jvmTest/**`, `composeApp/build.gradle.kts`, `gradle/libs.versions.toml`, `AGENTS.md`, `README.md`, `docs/*` | Agente de IA |
| 24/11/2026 | F2 | UI base completada y verificada: 7 pantallas con `@Preview` (Login, Catálogo, Solicitud, Comprobante, Reseñas, Mis préstamos, Admin), `Ruta`/`AppState`/`UiDataSource`, WebView multiplataforma (`expect @Composable`), `HtmlSanitizer` aplicado al comprobante y barrera de rol en navegación. `assembleVulnerableDebug assembleSeguraDebug` y `allTests` en verde (8 tests: +4 de navegación por rol). La matriz sigue sin filas marcadas: F3/F5 implementarán las VULN. | `composeApp/src/commonMain/kotlin/ec/edu/bibliosec/ui/**`, `composeApp/src/commonMain/kotlin/ec/edu/bibliosec/security/HtmlSanitizer.kt`, `composeApp/src/androidMain/**/ui/**`, `composeApp/src/jvmMain/**/ui/**`, `composeApp/src/jvmTest/NavegacionTest.kt`, `composeApp/build.gradle.kts`, `AGENTS.md`, `README.md`, `docs/*` | Agente de IA |
| 24/11/2026 | F3 | Implementación vulnerable completada: repositorios `data.vulnerable` con SQL concatenado (VULN-01/02), HTML sin escapar y WebView con JS activo (VULN-03), formulario sin validación (VULN-04), sesión SharedPreferences con contraseña en plano (VULN-05), logs `Log.d`/`println` (VULN-07), ruta admin sin rol (VULN-09) y overlay `src/vulnerable/AndroidManifest.xml` con `allowBackup=true` + cleartext + INTERNET (VULN-06). Todo marcado `// VULN-n`. `allTests` en verde (14 tests: 6 nuevos de explotación controlada). Manifiesto vulnerable verificado: `allowBackup=true`, `usesCleartextTraffic=true`, red permitida; segura sigue `allowBackup=false`. Matriz: 9 filas a 🟨; ✅ queda para F4 con evidencia real. | `composeApp/src/commonMain/**/vulnerable/**`, `composeApp/src/androidMain/**/vulnerable/**`, `composeApp/src/androidMain/**/segura/**`, `composeApp/src/vulnerable/**`, `composeApp/src/jvmMain/**/vulnerable/**`, `composeApp/src/jvmTest/VulnerabilidadTest.kt`, `di/ServiceLocator.kt`, `App.kt`, `MainActivity.kt`, `AGENTS.md`, `README.md`, `docs/*` | Agente de IA |
| 24/11/2026 | F4 | Matriz y pentesting inicial: exportada `docs/matriz-seguridad.md` con 9 filas y trazabilidad completa; creadas 9 carpetas de evidencia con payloads, comandos y resultados reales (tests JVM + manifiesto empaquetado). Semgrep: 7 hallazgos (`kotlin-sql-concatenation` ×4, `android-webview-js-enabled`, `kotlin-log-sensitive`, `kotlin-shared-prefs-password`) en `semgrep.json`/`.sarif`; `p/android` devolvió 404 y se sustituyó por `p/kotlin`. Detekt configurado para KMP: 11 hallazgos en `detekt.html`/`.sarif`. MobSF no ejecutado: daemon Docker ausente (`mobsf-estado.md`). `jadx` no instalado: VULN-08 sigue 🟨. Sin dispositivo conectado (`adb devices` vacío), por lo que no hay capturas. Matriz: 8 filas ✅, VULN-08 🟨. | `docs/matriz-seguridad.md`, `docs/evidencias/**`, `docs/reportes/**`, `.semgrep/biblio-rules.yml`, `config/detekt/detekt.yml`, `composeApp/build.gradle.kts`, `gradle/libs.versions.toml`, `docs/SeguimientoEntregables.md` | Agente de IA |
| 25/11/2026 | F4 (subsanación MobSF) | Docker ya operativo: contenedor `bibliosec-mobsf` levantado con API key. MobSF v4.6.9 ejecutado vía REST sobre ambos APK: vulnerable **50/100** (5 high, 4 warning, 2 info) y segura **60/100** (3 high, 3 warning, 2 info). Reportes `mobsf-vulnerable.pdf/.json` y `mobsf-segura.pdf/.json` en `docs/reportes/`; `mobsf-estado.md` reescrito con comandos y hallazgos. MobSF confirmó cleartext/backup en vulnerable y su ausencia en segura; ejecutó JADX internamente pero no se exportó `out/`, por lo que VULN-08 permanece 🟨. E-05 y criterio 5 de rúbrica pasan a ✅. | `docs/reportes/**`, `docs/matriz-seguridad.md`, `docs/SeguimientoEntregables.md` | Agente de IA |
| 25/11/2026 | F3/F4 (corrección UX reportada) | Tres arreglos tras prueba en dispositivo del usuario: (1) botón "Panel admin" visible también para LECTOR en el flavor vulnerable (`puedeVerAdmin` en `CatalogoScreen`), sigue oculto en segura; (2) SQL del buscador vulnerable simplificado a una sola línea para que `%' OR restringido=1 --` no cierre la app en `AndroidSqliteDriver`, con `runCatching` defensivo en `UiDataSource.libros`; (3) `insertarLibro` cambiado a `INSERT OR IGNORE` + `runCatching` en `UiDataSource.registrarLibro` para que pulsar varias veces no reviente por ISBN duplicado. `assembleVulnerableDebug assembleSeguraDebug allTests` en verde (14 tests). Hay que reinstalar el APK vulnerable. | `App.kt`, `CatalogoScreen.kt`, `LibroRepositoryVulnerable.kt`, `Biblioteca.sq`, `UiDataSource.kt` | Agente de IA |
| 25/11/2026 | F3/F4 (ajuste de demo) | Dos ajustes pedidos por el usuario: (1) el buscador vulnerable ahora mantiene `restringido = 0` dentro de cada `AND`, de modo que sin inyección solo aparecen libros públicos y con `%' OR restringido=1 --` aparecen los 3 restringidos; nuevo test `VULN-02 busqueda normal no muestra libros restringidos`; (2) el login tiene dos botones (`Inicio de sesion usuario` / `Inicio de sesion admin`) y `AppState.loginAdmin` navega a Admin sin rol en vulnerable, pero exige `BIBLIOTECARIO` en segura; nuevos tests de login admin vulnerable/segura. `assembleVulnerableDebug assembleSeguraDebug allTests` en verde (17 tests). Reinstalar ambos APK. | `LoginScreen.kt`, `AppState.kt`, `App.kt`, `LibroRepositoryVulnerable.kt`, `NavegacionTest.kt`, `VulnerabilidadTest.kt`, `docs/evidencias/**` | Agente de IA |
| 25/11/2026 | F3/F4 (corrección RBAC) | Petición final del usuario: eliminar "Panel admin" de la pantalla del usuario y verificar roles en ambos flavors. `CatalogoScreen` ya no recibe `onAdmin`/`rol`/`puedeVerAdmin`; `AppState.loginAdmin` y la ruta `Admin` exigen `Rol.BIBLIOTECARIO` también en vulnerable; campos de login vacíos para que se pidan usuario y contraseña; eliminado `AccesoVulnerable.kt`. SQLi sigue demostrando evasión de password con `biblio1'--`, pero un lector ya no entra al panel. Tests ajustados en verde (17 tests). VULN-09 pasa a 🟨 *mitigado en F4, re-test en F8*. | `CatalogoScreen.kt`, `LoginScreen.kt`, `AppState.kt`, `App.kt`, `AccesoVulnerable.kt` (eliminado), `NavegacionTest.kt`, `VulnerabilidadTest.kt`, `docs/matriz-seguridad.md`, `docs/evidencias/**` | Agente de IA |
| 25/11/2026 | F3/F4 (reversión a petición del usuario) | El usuario aclaró que **no** quería mitigar el rol todavía: solo separar los dos botones de login para que `' OR '1'='1' --` sirva tanto para usuario como para admin. Se restauró `AccesoVulnerable.kt`, `AppState.loginAdmin` vuelve a ignorar el rol en vulnerable (solo lo exige en segura) y `App.kt` usa el acceso vulnerable en ese flavor. Se mantienen campos vacíos y catálogo sin botón admin. Tests ajustados en verde (17 tests). VULN-09 vuelve a ✅ *explotado, sin mitigar (F5)*. | `ui/vulnerable/AccesoVulnerable.kt` (restaurado), `AppState.kt`, `App.kt`, `NavegacionTest.kt`, `VulnerabilidadTest.kt`, `docs/matriz-seguridad.md`, `docs/evidencias/**` | Agente de IA |
| 01/12/2026 | F5 (implementación segura) | Controles del flavor segura sin tocar el vulnerable: repositorios `data.segura` inyectados por `ServiceLocator`; `Validators` (rangos/allowlists) en UI y repositorio; `HtmlSanitizer` + `ComprobanteHtmlSegura` + WebView sin JS; PBKDF2 con hash en BD; `SessionStore` con `EncryptedSharedPreferences` (solo userId/rol/expiración); `AccessPolicy` en navegación + casos de uso + repositorio con rol leído de BD; `AppLogger` no-op en release; overlay `src/segura/AndroidManifest.xml` con `usesCleartextTraffic=false`, `networkSecurityConfig` y `dataExtractionRules`; R8 verificado en release. Nueva dependencia declarada: `androidx.security:security-crypto:1.1.0-alpha06`. 4 suites nuevas (Validators, HtmlSanitizer, AccessPolicy, Seguridad) y 13 tests de re-test: **42 tests, 0 fallos**. `assembleVulnerableDebug assembleSeguraDebug assembleSeguraRelease allTests detekt` en verde; Detekt 10 hallazgos, todos preexistentes. Artefacto (c) `mitigacion.md` añadido a las 9 VULN. Re-test manual, MobSF comparativo y `jadx` quedan para F8. | `data/segura/**`, `validation/Validators.kt`, `security/{AccessPolicy,SessionStore,AppLogger}.kt`, `androidMain/**/security/**`, `jvmMain/**/security/**`, `ui/segura/ComprobanteHtmlSegura.kt`, `ui/{AppState,UiDataSource}.kt`, `App.kt`, `di/ServiceLocator.kt`, `data/DatabaseModule.kt`, `Biblioteca.sq`, `src/segura/**`, `proguard-rules.pro`, `gradle/libs.versions.toml`, `composeApp/build.gradle.kts`, `jvmTest/**`, `docs/**` | Agente de IA |
| 01/12/2026 | F6 (pruebas) | Suites puras migradas a `commonTest` con `kotlin.test` (`ValidatorsTest` 7, `HtmlSanitizerTest` 4, `AccessPolicyTest` 3); `PasswordHasherTest` y los tests de inyección con BD en memoria siguen en `jvmTest` por depender del `actual`/JDBC. Plugin JaCoCo y tarea `jacocoJvmTestReport` acotada a `validation/` y `security/`: **100 % líneas (95/95)** y **96,4 % ramas (53/55)**. `jvmTest`: 49 tests; `testSeguraDebugUnitTest` y `testVulnerableDebugUnitTest`: 14 cada uno; 0 fallos. `assembleVulnerableDebug assembleSeguraDebug assembleSeguraRelease allTests detekt jacocoJvmTestReport` en verde; Detekt sigue en 10 hallazgos preexistentes. Reportes en `docs/reportes/jacoco.xml`, `jacoco.csv` y `jacoco-html/`, evidencia en `docs/evidencias/F6-pruebas.md`. | `composeApp/build.gradle.kts`, `src/commonTest/**`, `src/jvmTest/SeguridadTest.kt`, `docs/reportes/**`, `docs/evidencias/F6-pruebas.md`, `docs/ContextoProyecto.md`, `docs/SeguimientoEntregables.md` | Agente de IA |
| 01/12/2026 | F7 (CI/CD) | Creado `.github/workflows/devsecops.yml` con ramas reales verificadas (`main`, `feature/lab-vulnerabilidades`, `feature/lab-fix-vulnerabilidades`); no se inventó `lab-vulnerable`. Jobs: `sast` (Semgrep `p/kotlin` + reglas propias; rojo con `continue-on-error` en la rama vulnerable, verde excluyendo `vulnerable` en main/fix), `detekt-and-tests` (`detekt allTests jacocoJvmTestReport`) y `build` (APK debug de ambos flavors + release segura ofuscado), con artefactos. YAML validado y lógica SAST reproducida localmente: 7 hallazgos/EXIT=1 en vulnerable, 0/EXIT=0 en modo main/fix (`docs/reportes/semgrep-ci-*.sarif`). Sin ejecución en GitHub Actions: F7 queda 🟨 y no se afirma estado remoto ni duración. | `.github/workflows/devsecops.yml`, `README.md`, `docs/evidencias/F7-pipeline.md`, `docs/reportes/semgrep-ci-vulnerable.sarif`, `docs/reportes/semgrep-ci-segura.sarif`, `docs/ContextoProyecto.md`, `docs/SeguimientoEntregables.md` | Agente de IA |
| 01/12/2026 | F7 (verificación en Actions) | Run #1 falló en `android-actions/setup-android@v3`; corregido con `sdkmanager` del runner y `actions/setup-java@v5` (commit `d00fc69`). Run #2 en `feature/lab-fix-vulnerabilidades`: **`success`** en 7 min 36 s, 3 artefactos (`apks` 25 533 268 bytes, `semgrep-report`, `reports`). Para obtener la evidencia roja se llevó **solo el workflow** a `feature/lab-vulnerabilidades` (commit `7fadf75`; `git diff --stat 9a3ea81..7fadf75` = 1 archivo, sin código/mitigaciones): run #3 con SAST en **`failure`** y reporte publicado. F7 pasa a ✅; F8 es el siguiente paso. | `.github/workflows/devsecops.yml`, `docs/evidencias/F7-pipeline.md`, `AGENTS.md`, `docs/ContextoProyecto.md`, `docs/SeguimientoEntregables.md` | Agente de IA |
| 01/12/2026 | Corrección post-F7 (registro en segura) | El usuario probó manualmente los ataques (corregidos) y reportó que registrar un libro como admin en la app segura no funcionaba. Causa: `Validators.isbn` rechazaba códigos internos cortos (`I-004`) y `AppState` guardaba el error sin mostrarlo en `AdminScreen`; además `UiDataSource.registrarLibro` no delegaba en `LibroRepositorySegura`. Corrección: allowlist ampliado (letras/dígitos/guiones/espacios, ≥2 dígitos), delegación al repositorio seguro con RBAC y validación, mensaje de éxito/error visible en el panel y manejo de `AccesoDenegadoException`/`IllegalArgumentException`. Tests: `SeguridadTest.registrar libro como bibliotecario seguro persiste el libro` y casos nuevos de `ValidatorsTest`. `assembleVulnerableDebug assembleSeguraDebug assembleSeguraRelease allTests detekt jacocoJvmTestReport` en verde (50 tests; Detekt 10 hallazgos preexistentes). | `Validators.kt`, `UiDataSource.kt`, `AppState.kt`, `AdminScreen.kt`, `App.kt`, `SeguridadTest.kt`, `ValidatorsTest.kt`, `docs/reportes/jacoco.*`, `docs/evidencias/F6-pruebas.md` | Agente de IA |
| 01/12/2026 | F8 (re-test y reportes) | Re-test manual confirmado por el usuario sobre la app segura (ataques corregidos). MobSF re-scan vía REST en `bibliosec-mobsf`: vulnerable debug **49** (5 high), segura debug **57** (3 high), segura release+R8 **69** (1 high); PDF/JSON reales en `docs/reportes/mobsf-f8-*`. `jadx 1.5.7` exportó 8 333 fuentes del vulnerable debug y 2 975 del segura release (paquete `vulnerable` eliminado, clases ofuscadas `db/b.java`, etc.), comprimidos en `out_vuln.zip`/`out_segura.zip` con muestras legibles. Riesgo residual completado (3–6 Bajo) en matriz formal y tablero. F8 ✅; F9 pendiente. | `docs/evidencias/F8-retest.md`, `docs/evidencias/VULN-08/**`, `docs/reportes/mobsf-f8-*`, `docs/reportes/mobsf-estado.md`, `docs/matriz-seguridad.md`, `docs/SeguimientoEntregables.md` | Agente de IA |
| 01/12/2026 | F9 (informe IEEE) | Creado `docs/informe-ieee/informe.tex` con `\documentclass[10pt,conference]{IEEEtran}` (plantilla IEEE vigente), dos columnas, 11 secciones + apéndice, diagrama TikZ, tablas `booktabs` y 16 referencias IEEE; datos reales de F0--F8. Validación estructural: 12 entornos begin/end y llaves balanceadas. No hay `pdflatex`/`latexmk` en el entorno, por lo que el PDF no se generó aquí; el ensayo con `scrcpy` tampoco se realizó. Sin commit ni push por instrucción del usuario. F9 queda 🟨 *en curso*. | `docs/informe-ieee/informe.tex`, `docs/informe-ieee/README.md`, `docs/evidencias/F9-informe.md`, `docs/SeguimientoEntregables.md` | Agente de IA |
| 14/12/2026 | Arquitectura cliente-servidor | API en `server/` (179 tests) y app sin SQLDelight (42 tests JVM + 14 Android/variante; cobertura 94,5 % líneas, 91,0 % ramas). CI con job `servidor`, run en verde en `feature/lab-hibrido` (commit `44bd6ac`, 7 min 18 s). Informe y documentos actualizados a la API. Semgrep 0 fuera de `vulnerable`, Bandit 0 en segura (3 SQLi intencionales en vulnerable), Detekt 15 avisos. Pendiente repetir evidencias, re-test manual, MobSF y `jadx`. | `server/**`, `composeApp/**`, `.github/workflows/devsecops.yml`, `docs/**`, `README.md`, `AGENTS.md` | Agente de IA |
| 14/12/2026 | Evidencias sin dispositivo | Ataques a la API: 179 pruebas `pytest -v` en verde, resumen por VULN en `evidencias/api/`. `jadx 1.5.7` sobre APK nuevas: vulnerable 9 802 fuentes (91 clases de la app legibles) vs. segura release 3 336 (solo `MainActivity` legible). Detekt 15 → 8 (líneas largas y variable con ñ en `AdminScreen.kt`). `render.yaml` (solo API segura) y guía de despliegue en `server/README.md`. Informe actualizado. | `docs/evidencias/api/**`, `docs/evidencias/VULN-08/api/**`, `AdminScreen.kt`, `render.yaml`, `server/README.md`, `gradle.properties`, `docs/**` | Agente de IA |
| 14/12/2026 | Despliegue en Render | Base `bibliosec-db` (PostgreSQL 16, gratuita, caduca 13/01/2027) y servicio `bibliosec-api` desde el Blueprint de `feature/lab-hibrido` (commit `b2e3a10`). `/health` → `{"estado":"ok","modo":"segura"}`; `/libros` sin token → 401; CSP y `nosniff` presentes; HTTP → 301 a HTTPS. `bibliosec.apiUrl.segura` apunta a `https://bibliosec-api.onrender.com` y la APK release compila con esa URL (sin firmar). | `gradle.properties`, `docs/**` | Agente de IA |
| 15/12/2026 | Firma de la APK release | `signingConfig` release que lee `keystore.properties` (no versionado; sin él la release sale sin firmar, como en CI). Clave RSA 3072 PKCS12 local fuera del repo. `apksigner verify`: segura y vulnerable release firmadas (esquema v2), certificado `CN=BiblioSec, OU=Software Seguro, O=EPN, C=EC`, SHA-256 `30459e5c…9050f76`. Procedimiento en `GuiaReplicar.md` §6.1. | `composeApp/build.gradle.kts`, `.gitignore`, `docs/GuiaReplicar.md`, `docs/ContextoProyecto.md` | Agente de IA |

> **Instrucción:** agrega una fila nueva al final cada vez que alimentes este documento. No sobrescribas las filas anteriores.

---

## 8. Checklist final de calidad (sección 13 de la especificación)

- [x] Ninguna prueba se ejecutó contra sistemas de terceros.
- [x] Cada `VULN-n` tiene código vulnerable, payload, evidencia, mitigación y re-test.
- [x] La matriz mantiene trazabilidad Activo → Amenaza → Vulnerabilidad → Riesgo → Control → Contingencia.
- [x] Ambas apps conviven en el teléfono (sufijos `.vulnerable` / `.segura`).
- [x] `main` y `feature/lab-fix-vulnerabilidades` pasan el pipeline; `feature/lab-vulnerabilidades` conserva los reportes con hallazgos.
- [ ] Informe IEEE con diagrama, matriz y métricas.
- [ ] Credenciales de demo documentadas en el README y marcadas como **solo laboratorio**.
