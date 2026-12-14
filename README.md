# BiblioSec

Sistema de biblioteca móvil con laboratorio de vulnerabilidades (versión **vulnerable** vs. versión **segura**), con una app en **Kotlin Multiplatform + Compose Multiplatform** y una API en **Python + Flask + PostgreSQL** ([`server/`](server/README.md)). Sin Android Studio.

> Asignatura: **Desarrollo de Software Seguro**.
> Especificación maestra: `.docs/sistemaBiblioteca.md` (no versionada).
> Onboarding para agentes: [`AGENTS.md`](AGENTS.md) y [`docs/`](docs/).
> **¿Quieres levantarlo en tu PC?** Sigue la [guía para replicar](docs/GuiaReplicar.md).

---

## Estado del proyecto

| Fase | Estado |
| :--- | :--- |
| F0. Setup | ✅ Completada y verificada (dos APK con `applicationId` distinto) |
| F1. Dominio y BD | ✅ Completada y verificada (seed + tests `allTests` en verde) |
| F2. UI base | ✅ Completada (7 pantallas, `@Preview` y navegación por rol) |
| F3. Implementación vulnerable | ✅ Completada (payloads verificados; evidencia gráfica en F4) |
| F4. Matriz y pentesting | ✅ Completada (matriz + 8/9 evidencias + Semgrep/Detekt + MobSF 50→60; `jadx` pendiente) |
| F5. Implementación segura | ✅ Completada y verificada (01/12/2026) |
| F6. Pruebas | ✅ Completada (hoy: 42 tests JVM, 179 del servidor, 94,5 % líneas) |
| F7. CI/CD | ✅ Completada y verificada (run verde en fix + SAST rojo en vulnerable) |
| F8. Re-test y reportes | 🟨 Hecho sobre la versión con BD local; repetir sobre la versión con API |
| F9. Informe y defensa | 🟨 En curso: informe actualizado; faltan PDF y ensayo |

El avance detallado (matriz, entregables, evidencias y métricas) se lleva en [`docs/SeguimientoEntregables.md`](docs/SeguimientoEntregables.md).

---

## Requisitos del entorno

- **JDK 17 o superior** (verificado con JDK 21).
- **Android SDK Command Line Tools**: `platforms;android-36` y `build-tools;36.0.0` (`compileSdk=36`), con `ANDROID_HOME` configurado o un archivo `local.properties` con `sdk.dir`.
- **IDE:** Google Antigravity o VS Code con soporte Kotlin (NO se requiere Android Studio).
- Herramientas de auditoría (para fases posteriores): `adb`, `scrcpy`, `jadx`, Docker (MobSF) y `semgrep`.

Instalación rápida del SDK si hace falta:

```bash
sdkmanager --licenses
sdkmanager "platform-tools" "platforms;android-36" "build-tools;36.0.0"
```

---

## Servidor

La app necesita la API levantada. En Windows, sin Docker:

```powershell
cd server
.\run-local.ps1 up      # PostgreSQL + API segura (8080) + API vulnerable (8081), solo localhost
.\run-local.ps1 down
```

Requisitos, Docker Compose y rutas: [`server/README.md`](server/README.md).

---

## Compilación (F0)

```bash
./gradlew assembleVulnerableDebug assembleSeguraDebug
```

Se generan dos APK con distinto `applicationId` que pueden convivir en el mismo dispositivo:

- `composeApp/build/outputs/apk/vulnerable/debug/composeApp-vulnerable-debug.apk` → `ec.edu.bibliosec.vulnerable`
- `composeApp/build/outputs/apk/segura/debug/composeApp-segura-debug.apk` → `ec.edu.bibliosec.segura`

Instalación y proyección en dispositivo propio:

```bash
adb install -r composeApp/build/outputs/apk/vulnerable/debug/composeApp-vulnerable-debug.apk
adb install -r composeApp/build/outputs/apk/segura/debug/composeApp-segura-debug.apk
scrcpy
```

Pruebas y análisis estático (fases F6/F7):

```bash
./gradlew allTests
./gradlew detekt
./gradlew jacocoJvmTestReport   # cobertura de validation/ y security/
```

---

## CI/CD (F7)

Workflow: [`.github/workflows/devsecops.yml`](.github/workflows/devsecops.yml). Usa **los nombres reales de ramas** del repositorio (verificados con `git branch -a`): `main`, `feature/lab-vulnerabilidades` y `feature/lab-fix-vulnerabilidades`. No existe una rama `lab-vulnerable`.

- En `feature/lab-vulnerabilidades`: se escanea todo; los hallazgos esperados quedan como reporte.
- En `main`, `feature/lab-hibrido` y `feature/lab-fix-vulnerabilidades`: se excluyen las carpetas `vulnerable` y se espera **verde**.
- Todos los pushes/PRs ejecutan `detekt`, `allTests`, `jacocoJvmTestReport` y las pruebas y SAST del servidor; si pasan, se publican los APK.

Detalle y alcance de la verificación: [`docs/evidencias/F7-pipeline.md`](docs/evidencias/F7-pipeline.md).

---

## Credenciales de demostración — SOLO LABORATORIO

Estas credenciales son ficticias y se usan únicamente en el emulador o en un dispositivo propio. **Está prohibido usarlas o probarlas contra sistemas de terceros.**

| Usuario | Contraseña | Rol | Código de estudiante |
| :--- | :--- | :--- | :--- |
| `lector1` | `lector123` | LECTOR | `E2024001` |
| `lector2` | `lector456` | LECTOR | `E2024002` |
| `biblio1` | `admin123` | BIBLIOTECARIO | — |

---

## Versiones fijadas

Definidas en `gradle/libs.versions.toml`:

| Componente | Versión |
| :--- | :--- |
| Gradle (wrapper) | 9.5.0 |
| Kotlin | 2.4.10 |
| Android Gradle Plugin | 9.0.1 |
| Compose Multiplatform | 1.11.1 |
| androidx.activity | 1.13.0 |
| androidx.security.crypto | 1.1.0-alpha06 |

> AGP 9.0 mantiene temporalmente el modelo clásico (`com.android.application` + KMP en el mismo módulo) mediante las banderas `android.builtInKotlin=false` y `android.newDsl=false` en `gradle.properties`. Esto permite los flavors y source sets por variante que exige el laboratorio. Revisar antes de migrar a AGP 10.0.
