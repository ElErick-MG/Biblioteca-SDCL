# F6 — Pruebas automatizadas: evidencia

**Fecha:** 01/12/2026 · **Rama:** `feature/lab-fix-vulnerabilidades`.

## Comando ejecutado

```bash
./gradlew assembleVulnerableDebug assembleSeguraDebug assembleSeguraRelease \
  allTests detekt jacocoJvmTestReport
# BUILD SUCCESSFUL
```

## Suites y resultados reales

`commonTest` (kotlin.test, multiplataforma): `ValidatorsTest` (7), `HtmlSanitizerTest` (4), `AccessPolicyTest` (3).

`jvmTest` (JUnit4 + JDBC en memoria cuando hace falta BD): `DatabaseSeedTest` (2), `NavegacionTest` (6), `PasswordHasherTest` (2), `VulnerabilidadTest` (8, explotación F3/F4), `SeguridadTest` (17, re-test F5/F6 — incluye los casos de inyección SQL contra repositorios seguros).

| Task | Tests | Fallos |
| :--- | ---: | ---: |
| `jvmTest` | **50** | 0 |
| `testSeguraDebugUnitTest` (commonTest en Android) | 14 | 0 |
| `testVulnerableDebugUnitTest` (commonTest en Android) | 14 | 0 |

> `PasswordHasherTest` y los tests de SQL con BD en memoria permanecen en `jvmTest`: el primero usa el `actual` de plataforma (`android.util.Base64` / `java.util.Base64`) y el segundo necesita `JdbcSqliteDriver`. El resto de la sección 9 está en `commonTest` y se ejecuta en JVM y Android.

## Cobertura JaCoCo (objetivo ≥80 % en `validation/` y `security/`)

Tarea `jacocoJvmTestReport`, acotada a los paquetes `ec.edu.bibliosec.validation` y `ec.edu.bibliosec.security` (incluye los `actual` JVM de `security/`).

| Paquete | Clases | Líneas cubiertas | Cobertura de líneas | Ramas cubiertas | Cobertura de ramas |
| :--- | ---: | :--- | ---: | :--- | ---: |
| `validation` | 4 | 37/37 | **100 %** | 41/44 | **93,2 %** |
| `security` | 12 | 62/62 | **100 %** | 18/19 | **94,7 %** |
| **Total** | 16 | **99/99** | **100 %** | **59/63** | **93,7 %** |

Reportes versionados: [`jacoco.xml`](../reportes/jacoco.xml), [`jacoco.csv`](../reportes/jacoco.csv) y [`jacoco-html/`](../reportes/jacoco-html/index.html).

## Detekt

Tras F6 se mantienen **10 hallazgos**, todos preexistentes (7 en `AdminScreen.kt`, 1 en `UiDataSource.kt`, 2 en los `PasswordHasher` de Android/JVM). `commonTest` fue añadido al source set analizado por Detekt y no aporta hallazgos nuevos.

## Regresión posterior (corrección del registro de libros en segura)

Tras la prueba manual del usuario se añadió el test `SeguridadTest.registrar libro como bibliotecario seguro persiste el libro`, que verifica login como `biblio1`, registro con código interno `I-004`, incremento del número de libros y mensaje de confirmación. `ValidatorsTest` amplió sus casos con `I-004` y un ISBN con espacios. La cobertura y los conteos de arriba ya incluyen esos cambios (50 tests JVM).

## Pendiente

- F7: pipeline que ejecute estos comandos en CI y publique los reportes como artefactos.
- F8: re-test manual en dispositivo; la cobertura automatizada no sustituye la evidencia en pantalla.
