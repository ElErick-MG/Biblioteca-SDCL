# F7 — CI/CD: evidencia y alcance real

**Fecha:** 01/12/2026 · **Rama actual:** `feature/lab-fix-vulnerabilidades`.

## Ramas reales (verificadas con `git branch -a`)

```text
main
feature/lab-vulnerabilidades        ← laboratorio vulnerable
feature/lab-fix-vulnerabilidades    ← rama de parches (actual)
remotes/origin/main
remotes/origin/feature/lab-vulnerabilidades
remotes/origin/feature/lab-fix-vulnerabilidades
```

**No existe** una rama `lab-vulnerable`. El workflow usa los nombres reales y no inventa otros.

## Workflow creado

`.github/workflows/devsecops.yml`:

| Job | Qué hace | Comportamiento esperado |
| :--- | :--- | :--- |
| `sast` | `pip install semgrep` + `semgrep scan --config p/kotlin --config .semgrep/biblio-rules.yml --sarif --output semgrep.sarif --error composeApp/src` | **Rojo** en `feature/lab-vulnerabilidades` (`continue-on-error` para conservar el reporte); **verde** en `main` y `feature/lab-fix-vulnerabilidades` excluyendo `vulnerable` |
| `detekt-and-tests` | `./gradlew detekt allTests jacocoJvmTestReport` | Verde: 49 tests JVM + 14 Android/variante, cobertura 100 % líneas |
| `build` | `./gradlew assembleVulnerableDebug assembleSeguraDebug assembleSeguraRelease` | APKs publicados como artefacto `apks` |

Disparadores: `push` a las tres ramas reales y todo `pull_request`. En PRs se decide el modo SAST con `github.head_ref`; en push, con `github.ref_name`.

> Se usa `--exclude vulnerable` (patrón gitignore-style que excluye cualquier directorio `vulnerable`). El patrón `'**/vulnerable/**'` produjo un error de ruta con Semgrep 1.187 en Windows, por lo que se prefirió el equivalente simple y verificado.

## Verificación local de la lógica SAST

```bash
$env:PYTHONUTF8 = "1"
# Modo laboratorio (rama feature/lab-vulnerabilidades)
semgrep scan --config p/kotlin --config .semgrep/biblio-rules.yml \
  --sarif --output semgrep-ci-vulnerable.sarif --error composeApp/src
# EXIT=1 — 7 hallazgos (igual que F4)

# Modo parche/main
semgrep scan --config p/kotlin --config .semgrep/biblio-rules.yml \
  --exclude vulnerable \
  --sarif --output semgrep-ci-segura.sarif --error composeApp/src
# EXIT=0 — 0 hallazgos
```

Reportes reales: [`semgrep-ci-vulnerable.sarif`](../reportes/semgrep-ci-vulnerable.sarif) y [`semgrep-ci-segura.sarif`](../reportes/semgrep-ci-segura.sarif).

Validación del YAML:

```bash
python -c "import yaml; d=yaml.safe_load(open('.github/workflows/devsecops.yml')); print(list(d['jobs']))"
# ['sast', 'detekt-and-tests', 'build']
```

Los comandos de los otros dos jobs ya se ejecutaron en F6 con `BUILD SUCCESSFUL`.

## Ejecuciones reales en GitHub Actions

### Run #1 — fallo del setup de Android (subsanado)

Run [`46703285972`](https://github.com/ElErick-MG/Biblioteca-SDCL/actions/runs/46703285972), commit `d1070b2`, duración 30 s: SAST ✅, `Detekt, tests y cobertura` ❌ en el paso `android-actions/setup-android@v3`, build ⏭. La API expone el paso fallido (los logs completos requieren login). Corrección: `sdkmanager` del runner + `actions/setup-java@v5`, commit `d00fc69`.

### Run #2 — rama `feature/lab-fix-vulnerabilidades` (VERDE)

Run [`46704950293`](https://github.com/ElErick-MG/Biblioteca-SDCL/actions/runs/46704950293), commit `d00fc69`, `status: completed`, **`conclusion: success`**, 17:35:36Z → 17:43:12Z (7 min 36 s).

| Job | Conclusión | Detalle real |
| :--- | :--- | :--- |
| `SAST (Semgrep)` | ✅ success | 0 hallazgos (`--exclude vulnerable`) |
| `Detekt, tests y cobertura` | ✅ success | `detekt allTests jacocoJvmTestReport` completo |
| `APK (vulnerable + segura)` | ✅ success | 3 artefactos publicados: `apks` (25 533 268 bytes), `semgrep-report` (2 783), `reports` (203 285) |

### Run #3 — rama `feature/lab-vulnerabilidades` (ROJO en SAST)

Run [`46706273573`](https://github.com/ElErick-MG/Biblioteca-SDCL/actions/runs/46706273573), commit `7fadf75`. El job `SAST (Semgrep)` terminó en **`failure`**: el paso `Escanear código Kotlin` falló por los hallazgos del código vulnerable (7 reproducidos localmente) y el paso `Publicar reporte Semgrep` terminó en `success`, conservando la evidencia. Gracias al `continue-on-error` del job, el reporte queda disponible aunque el check aparezca en rojo.

El commit de la rama vulnerable es **solo CI**: `git diff --stat 9a3ea81..7fadf75` muestra únicamente `.github/workflows/devsecops.yml` (137 líneas). No se añadió código, mitigación ni implementación ajena; el flujo vulnerable F4 permanece intacto.

> Al consultar el run #3, el job `Detekt, tests y cobertura` seguía ejecutándose (Gradle en el runner). Esa rama no tiene la tarea `jacocoJvmTestReport` (F6), por lo que ese job también fallará; no afecta a la evidencia roja del SAST ni al criterio de aceptación de F7.

F7 queda ✅: pipeline verde en `feature/lab-fix-vulnerabilidades`, SAST rojo en `feature/lab-vulnerabilidades` y APK descargable. Siguiente fase: F8 (re-test manual, MobSF/jadx comparativos y riesgo residual).
