# Contexto del Proyecto — BiblioSec

> **Propósito de este archivo:** responder *qué proyecto es este y dónde estamos parados* para que un agente de IA pueda retomar el trabajo sin reconstruir el contexto desde cero.
> **Estado verificado:** 14/12/2026 (arquitectura con API; F8 por repetir sobre esta versión; F9 en curso).
> **Reglas de trabajo:** ver [`../AGENTS.md`](../AGENTS.md).

---

## 1. Ficha de identidad

| Campo | Valor |
| :--- | :--- |
| Asignatura | Desarrollo de Software Seguro |
| Nombre del proyecto | `BiblioSec` |
| Naturaleza | Sistema de biblioteca móvil **con laboratorio de vulnerabilidades**: versión *vulnerable* vs. versión *segura* de la misma app |
| Objetivo general | Diseñar, desarrollar, auditar y asegurar una aplicación de biblioteca integrando seguridad en todo el SDLC (DevSecOps), análisis de riesgos, pentesting controlado y CI/CD |
| Dominio | Biblioteca universitaria: **lectores** buscan libros y solicitan préstamos; el **bibliotecario** aprueba/rechaza, registra libros y marca devoluciones |
| Stack | Kotlin Multiplatform + Compose Multiplatform; API Python + Flask + PostgreSQL; **sin Android Studio** |
| IDE / entorno | Google Antigravity o VS Code + JDK 17+ + Android SDK Command Line Tools |
| Repositorio | GitHub con ramas reales `feature/lab-vulnerabilidades` (hallazgos), `feature/lab-fix-vulnerabilidades` (parches) y `main` (pipeline en verde) |

### Regla ética

Todo pentesting se realiza **estrictamente en entorno local controlado** (emulador o dispositivo físico propio). **Está prohibido probar sobre sistemas de terceros.** Las credenciales de demo son **solo de laboratorio** y deben quedar documentadas en el README.

### Cronograma de referencia

- **Primer avance** (aula virtual + mini presentación): 13/11/2026 — **ya transcurrido**. Si no se entregó, priorizar F1–F4 como base de la entrega final.
- **Entrega final y defensa técnica:** jueves 21 y viernes 22 de enero de 2027.

---

## 2. Estado actual del repositorio

Contenido real verificado en la raíz:

```
Biblioteca-SDCL/
├── .docs/                 # documentación personal (IGNORADA por Git)
├── docs/                  # entregables versionados (onboarding + seguimiento)
├── composeApp/            # módulo KMP: commonMain + androidMain, flavors, cliente de la API
├── server/                # API Flask + PostgreSQL (modos segura y vulnerable)
├── gradle/                # wrapper + libs.versions.toml
├── gradlew / gradlew.bat
├── .gitignore / gradle.properties / local.properties (ignorado)
├── settings.gradle.kts / build.gradle.kts
├── AGENTS.md / README.md
└── build/                 # reports y salidas de Gradle (ignorado)
```

**F0 verificada:** `./gradlew assembleVulnerableDebug assembleSeguraDebug` termina en `BUILD SUCCESSFUL`. Se generan:

- `composeApp/build/outputs/apk/vulnerable/debug/composeApp-vulnerable-debug.apk` → `ec.edu.bibliosec.vulnerable`, label `BiblioSec (VULN)`, `SECURE_MODE=false`.
- `composeApp/build/outputs/apk/segura/debug/composeApp-segura-debug.apk` → `ec.edu.bibliosec.segura`, label `BiblioSec (SEGURA)`, `SECURE_MODE=true`.

**F1 verificada:** `./gradlew allTests` termina en `BUILD SUCCESSFUL` (4 tests). El seed crea 3 usuarios, 13 libros (3 restringidos), 2 préstamos y 2 reseñas; `PasswordHasher` produce hashes PBKDF2 con salt distinto y `verify` funciona.

**F2 verificada:** 7 pantallas funcionales con `@Preview` (Login, Catálogo, Solicitud, Comprobante con WebView, Reseñas, Mis préstamos y Panel admin), navegación por rol y 4 tests de navegación. `./gradlew allTests` pasa con **8 tests** en total.

**F3 verificada:** repositorios y componentes vulnerables aislados en `...data.vulnerable` / `...ui.vulnerable` y marcados con `// VULN-n`. `./gradlew allTests` pasa con **14 tests**: los payloads de SQLi en login y buscador, XSS en comprobante, datos inválidos, sesión en texto plano y RBAC roto funcionan; el manifiesto vulnerable empaquetado tiene `allowBackup=true`, `usesCleartextTraffic=true`, permiso INTERNET y `network_security_config` con cleartext (el de segura permanece con `allowBackup=false`).

**F4 verificada:** matriz exportada a `docs/matriz-seguridad.md` (9 filas, riesgo inicial y contingencias); 9 carpetas de evidencia con payloads y resultados reales; Semgrep 7 hallazgos y Detekt 11 hallazgos con reportes en `docs/reportes/`. MobSF ejecutado vía Docker el 25/11: vulnerable **50/100** (5 high, 4 warning) vs. segura **60/100** (3 high, 3 warning); PDF/JSON en `docs/reportes/`. `jadx` aún no se exporta como herramienta independiente, por lo que VULN-08 sigue 🟨 (MobSF lo ejecutó internamente). No había dispositivo conectado (`adb devices` vacío), así que no hay capturas de pantalla.

**F5 verificada (01/12/2026):** repositorios `data.segura` inyectados por `ServiceLocator` solo cuando `secureMode=true`; `Validators` (rangos/allowlists), `HtmlSanitizer` + `ComprobanteHtmlSegura` + WebView sin JS, PBKDF2 con hash en BD, `SessionStore` con `EncryptedSharedPreferences` (solo userId/rol/expiración), `AccessPolicy` en navegación + casos de uso + repositorio, `AppLogger` no-op en release, overlay `src/segura/AndroidManifest.xml` con cleartext/backup desactivados y R8 activo en release. `./gradlew assembleVulnerableDebug assembleSeguraDebug assembleSeguraRelease allTests detekt` → **BUILD SUCCESSFUL, 42 tests, 0 fallos**. Evidencia consolidada en `docs/evidencias/F5-controles.md` y `mitigacion.md` por VULN.

**F6 verificada (01/12/2026):** suites puras migradas a `commonTest` con `kotlin.test` (`ValidatorsTest`, `HtmlSanitizerTest`, `AccessPolicyTest`); `PasswordHasherTest` y `SeguridadTest` (inyección SQL con JDBC) permanecen en `jvmTest` por depender del `actual` de plataforma. Tarea `jacocoJvmTestReport` acotada a `validation/` y `security/`: **100 % de líneas (99/99)** y **93,7 % de ramas (59/63)**, superando el objetivo ≥80 %. `jvmTest`: 50 tests; unit tests Android: 14 por variante; 0 fallos. Reportes en `docs/reportes/jacoco.*` y evidencia en `docs/evidencias/F6-pruebas.md`.

**F7 verificada (01/12/2026):** `.github/workflows/devsecops.yml` con los nombres reales de ramas; no existe `lab-vulnerable`. En GitHub Actions: run #2 (`46704950293`) **`success`** en `feature/lab-fix-vulnerabilidades` con 7 min 36 s y artefactos `apks` (25,5 MB), `semgrep-report` y `reports`; run #3 (`46706273573`) con **SAST en `failure`** en `feature/lab-vulnerabilidades` y reporte publicado. El commit `7fadf75` de la rama vulnerable añadió **solo el workflow** (`git diff --stat`: 1 archivo), sin tocar código, mitigaciones ni el flujo F4. Evidencia en `docs/evidencias/F7-pipeline.md`.

**F8 verificada (01/12/2026):** re-test manual confirmado por el usuario (ataques corregidos en la app segura); MobSF re-scan con puntajes **49** (vulnerable debug) → **57** (segura debug) → **69** (segura release con R8); `jadx 1.5.7` exportó 8 333 fuentes del vulnerable y 2 975 del segura release (paquete `vulnerable` eliminado, clases ofuscadas), comprimidas en `out_vuln.zip`/`out_segura.zip`. Riesgo residual completado (3–6 Bajo). Evidencia en `docs/evidencias/F8-retest.md`.

**Cambio a cliente-servidor (diciembre 2026):** por pedido del docente se añadió una API en Python + Flask + PostgreSQL (`server/`) y se eliminó la base local SQLDelight de la app. Verificado el 14/12/2026: 179 tests del servidor, 42 JVM y 14 por variante Android; cobertura 94,5 % líneas y 91,0 % ramas; GitHub Actions en verde en `feature/lab-hibrido` (commit `44bd6ac`). Las verificaciones F0–F8 descritas arriba corresponden a la versión anterior.

**Hecho sin dispositivo (14/12/2026):** evidencia de ataques a la API (`docs/evidencias/api/`), `jadx` sobre las APK nuevas (`docs/evidencias/VULN-08/api/`), Detekt 15 → 8 avisos y `render.yaml` para publicar la API segura.

**Render (14/12/2026):** API segura publicada en https://bibliosec-api.onrender.com (servicio `bibliosec-api` y base `bibliosec-db`, plan gratuito, región Virginia). Comprobado: `/health` responde `modo: segura`, `/libros` sin token da 401, cabeceras CSP y `nosniff`, HTTP redirige a HTTPS. La base gratuita caduca el 13/01/2027.

**Pendiente:** recrear la base de Render antes de la defensa; firmar la APK release; repetir en dispositivo las evidencias de la app, el re-test manual y MobSF; generar el PDF del informe; ensayar la demo; llevar el trabajo a `main`.

> Distinción importante: `.docs/` (ignorado, especificación de entrada) ≠ `docs/` (versionado, entregables del proyecto).

---

## 3. Fuentes de verdad y mapa de documentación

| Documento | Rol |
| :--- | :--- |
| `.docs/sistemaBiblioteca.md` | **Fuente maestra.** Secciones 0–13: instrucciones al agente, alcance, arquitectura, entorno, modelo de datos, metodología, catálogo VULN, pantallas, esqueletos de código, pruebas, CI/CD, rúbrica, fases y checklist. |
| `.docs/indicaciones.md` | Guía académica original (sin el dominio de biblioteca aún aplicado). |
| `AGENTS.md` | Cómo debe trabajar el agente dentro del repo. |
| `docs/ContextoProyecto.md` | Este archivo: dónde estamos. |
| `docs/Requisitos.md` | Qué debe cumplir la app (HU, RF, RN, RS, RD, RT, RC, RE). |
| `docs/Arquitectura.md` | Cómo está construida: capas, flavors, BD, seguridad, decisiones. |
| `docs/SeguimientoEntregables.md` | **Documento vivo**: matriz borrador, checklist de entregables, evidencias, métricas y registro de cambios; se alimenta fase por fase según la rúbrica. |
| `docs/matriz-seguridad.md` | Matriz de riesgos formal (pendiente, F4; se exporta desde `SeguimientoEntregables.md` §3). |
| `docs/evidencias/VULN-0X/` | Evidencias por vulnerabilidad (pendiente, F4/F8). |
| `docs/reportes/` | Semgrep / Detekt / MobSF (pendiente, F4/F7/F8). |

---

## 4. Roadmap y estado de fases

| Fase | Nombre | Estado |
| :--- | :--- | :--- |
| F0 | Setup (KMP, SQLDelight, Compose, flavors) | ✅ COMPLETADA y verificada (24/11/2026) |
| F1 | Dominio y base de datos + seed | ✅ COMPLETADA y verificada (24/11/2026) |
| F2 | UI base y navegación por rol | ✅ COMPLETADA y verificada (24/11/2026) |
| F3 | Implementación vulnerable (`// VULN-n`) | ✅ COMPLETADA y verificada (24/11/2026) |
| F4 | Matriz de seguridad y pentesting inicial | ✅ COMPLETADA y verificada (24/11/2026) |
| F5 | Implementación segura y controles | ✅ COMPLETADA y verificada (01/12/2026) — 42 tests, R8 release y manifiesto seguro verificados |
| F6 | Pruebas automatizadas | ✅ COMPLETADA y verificada (01/12/2026) — 50 tests JVM + 14 Android/variante, cobertura 100 % líneas / 93,7 % ramas |
| F7 | CI/CD (GitHub Actions) | ✅ COMPLETADA y verificada (01/12/2026) — run fix `success` + APK; SAST vulnerable `failure` |
| F8 | Re-test, reportes y métricas | 🟨 Hecho en la versión con BD local (01/12/2026); falta repetir sobre la versión con API |
| F9 | Informe IEEE, presentación y defensa | 🟨 EN CURSO — `informe.tex` actualizado a la API; falta compilar PDF y ensayar la demo |

---

## 5. Dominio funcional

### Módulos (M1–M5)

| Módulo | Descripción | Vulnerabilidades que provoca |
| :--- | :--- | :--- |
| **M1. Login y roles** | Autenticación con roles Lector / Bibliotecario | SQLi en login, almacenamiento inseguro, logs con credenciales, control de acceso roto |
| **M2. Catálogo y buscador** | Búsqueda por título, autor o ISBN | SQLi → fuga de libros restringidos |
| **M3. Solicitud de préstamo** | Formulario con días, código de estudiante y observación | Input validation deficiente |
| **M4. Comprobante y reseñas** | Ticket digital en `WebView` y reseñas de libros | XSS |
| **M5. Panel del bibliotecario** | Aprobación, alta de libros y devoluciones | RBAC roto, exposición de datos |
| **BD del servidor** | PostgreSQL | Almacenamiento inseguro, ingeniería inversa del APK |

### Historias de usuario mínimas

| ID | Rol | Historia | Módulo |
| :--- | :--- | :--- | :--- |
| HU-01 | Todos | Iniciar sesión con usuario y contraseña según el rol | M1 |
| HU-02 | Lector | Buscar libros por título, autor o ISBN | M2 |
| HU-03 | Lector | Solicitar préstamo indicando días (1–15), código de estudiante y observación | M3 |
| HU-04 | Lector | Ver comprobante digital con título y observación | M4 |
| HU-05 | Lector | Dejar y leer reseñas de un libro | M4 |
| HU-06 | Bibliotecario | Aprobar o rechazar préstamos pendientes | M5 |
| HU-07 | Bibliotecario | Registrar libros (incluyendo *restringidos / uso interno*) | M5 |
| HU-08 | Bibliotecario | Marcar la devolución de un libro | M5 |
| HU-09 | Sistema | Un lector **no** debe acceder a pantallas ni acciones del bibliotecario | M1/M5 |

---

## 6. Catálogo de vulnerabilidades (VULN-01 … VULN-09)

| ID | Vulnerabilidad | Riesgo (P×I) | Artefactos pendientes |
| :--- | :--- | :--- | :--- |
| VULN-01 | SQLi en login (CWE-89) | 25 Alto | Código, payload, mitigación, re-test |
| VULN-02 | SQLi en buscador → libros restringidos (CWE-89) | 16 Alto | Ídem |
| VULN-03 | XSS en comprobante y reseñas (CWE-79) | 16 Alto | Ídem |
| VULN-04 | Input validation deficiente en préstamo (CWE-20) | 15 Alto | Ídem |
| VULN-05 | Almacenamiento inseguro de credenciales y sesión (CWE-256/312) | 20 Alto | Ídem |
| VULN-06 | Tráfico en claro / cleartext (CWE-319) | 6 Bajo | Ídem |
| VULN-07 | Backup habilitado + logs sensibles (CWE-532/921) | 16 Alto | Ídem |
| VULN-08 | Ingeniería inversa sin ofuscación (CWE-693) | 12 Medio | Ídem |
| VULN-09 *(bonus)* | Control de acceso roto en panel admin (CWE-862/285) | 20 Alto | Ídem |

Las 7 vulnerabilidades exigidas por la guía se cubren con VULN-01 a VULN-08 (SQLi dividida en login y búsqueda); VULN-09 es valor agregado.

---

## 7. Entregables y rúbrica (10,0 puntos)

**Entregables:** repo con historial de correcciones · diagrama de arquitectura · matriz de seguridad · evidencias de explotación/mitigación/re-test · reportes SAST/DAST (antes y después) · pipeline CI/CD con evidencia · demo en vivo con ambas apps + `scrcpy` · informe técnico IEEE con métricas.

| Criterio | Puntos |
| :--- | :---: |
| Análisis de activos, amenazas, vulnerabilidades, riesgos y matriz | 2,0 |
| Pentesting controlado (SQLi, XSS, Input Validation y controles móviles) | 2,0 |
| Diseño/arquitectura y aplicación de controles | 1,5 |
| Corrección, mitigación, contingencia y re-test | 1,5 |
| Reporte SAST/DAST (Semgrep, Detekt, MobSF) | 1,0 |
| Pipeline CI/CD | 1,0 |
| Informe IEEE, presentación y defensa | 1,0 |

---

## 8. Glosario rápido

| Término | Significado en este proyecto |
| :--- | :--- |
| **Flavor** | Variante de build (`vulnerable` / `segura`) con distinto `applicationIdSuffix`: permite instalar ambas apps a la vez |
| **Product flavors vs. build types** | Se usan *product flavors* en la dimensión `modo` en lugar de build types para poder diferenciar también el `AndroidManifest` |
| **ServiceLocator** | Punto de composición en `commonMain/di` que elige el cliente de la API según `SECURE_MODE` |
| **Expect/actual** | Mecanismo KMP para declarar en `commonMain` (`PasswordHasher`, `SessionStore`) e implementar por plataforma |
| **VULN-n** | Identificador de vulnerabilidad; también etiqueta del comentario en el código y del folder de evidencias |
| **Re-test** | Repetir el mismo payload sobre la versión segura y verificar que falla |
| **Matriz** | Tabla con trazabilidad Activo → Amenaza (STRIDE) → Vulnerabilidad (CWE/OWASP) → P×I → Control → Contingencia → Evidencia |
| **feature/lab-vulnerabilidades / main** | Rama con hallazgos (pipeline rojo esperado) / rama con parches (pipeline verde) |

---

## 9. Próximo paso concreto para un agente

F9 está en curso: `docs/informe-ieee/informe.tex` ya contiene el informe IEEE completo (11 secciones, diagrama TikZ, tablas y 16 referencias). Para cerrarla:

1. Compilar `informe.tex` en Overleaf o TeX Live con `IEEEtran.cls` y guardar `informe.pdf` en `docs/informe-ieee/`.
2. Ensayar el guion de 12 pasos del apéndice en dispositivo propio con `scrcpy` y ambas apps instaladas.
3. Preparar la presentación solo si el docente la pide como archivo independiente.

Antes de cerrar F9 hay que repetir las mediciones marcadas con † en el informe.
