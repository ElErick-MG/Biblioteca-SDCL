# F5 — Implementación segura: evidencia consolidada

**Fecha:** 01/12/2026 · **Rama:** `feature/lab-fix-vulnerabilidades` · **Sin cambio de rama.**

## Comandos ejecutados y resultado real

```bash
./gradlew assembleVulnerableDebug assembleSeguraDebug allTests detekt
# BUILD SUCCESSFUL — 42 tests, 0 fallos

./gradlew assembleSeguraRelease
# BUILD SUCCESSFUL — APK ofuscado con R8 (1 336 177 bytes)
```

### Desglose de tests (`composeApp/build/test-results/jvmTest/*.xml`)

| Suite | Tests | Fallos |
| :--- | ---: | ---: |
| `DatabaseSeedTest` | 2 | 0 |
| `NavegacionTest` | 6 | 0 |
| `PasswordHasherTest` | 2 | 0 |
| `VulnerabilidadTest` (explotación F3/F4) | 8 | 0 |
| `ValidatorsTest` | 5 | 0 |
| `HtmlSanitizerTest` | 3 | 0 |
| `AccessPolicyTest` | 3 | 0 |
| `SeguridadTest` (re-test F5) | 13 | 0 |
| **Total** | **42** | **0** |

> La variante vulnerable **sigue explotable**: los 8 tests de `VulnerabilidadTest` pasan igual que en F4. F5 solo añade controles al flavor segura.

### Detekt

Tras F5: **10 hallazgos**, todos preexistentes (7 `MaxLineLength`/`VariableNaming` en `AdminScreen.kt`, 1 `ReturnCount` en `UiDataSource.kt`, 2 `ReturnCount` en los `PasswordHasher` de Android/JVM). **Ningún hallazgo nuevo introducido por F5.** El histórico de F4 era 11; la diferencia es una línea larga de `App.kt` que se reformateó.

### Manifiesto segura fusionado (release)

Archivo: `composeApp/build/intermediates/packaged_manifests/seguraRelease/processSeguraReleaseManifestForPackage/AndroidManifest.xml`

- `android:allowBackup="false"`
- `android:usesCleartextTraffic="false"`
- `android:networkSecurityConfig="@xml/network_security_config"`
- `android:dataExtractionRules="@xml/data_extraction_rules"`
- Sin permiso `android.permission.INTERNET`
- Único componente propio exportado: `MainActivity` (LAUNCHER)

### Tamaños de APK

| Variante | Build | Tamaño |
| :--- | :--- | ---: |
| vulnerable | debug | 12 684 511 bytes |
| segura | debug | 12 685 128 bytes |
| segura | release (R8) | 1 336 177 bytes |

## Pendiente para F8 (no inventado aquí)

- Re-test manual en dispositivo: SQLi, XSS, días inválidos, RBAC y extracción ADB sobre la app segura.
- MobSF comparativo sobre el APK release ofuscado y exportación explícita de `jadx`.
- Riesgo residual (P×I) en la matriz.
