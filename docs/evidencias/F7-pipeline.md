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

## Ejecución real #1 (push del commit `d1070b2`)

Run [`46703285972`](https://github.com/ElErick-MG/Biblioteca-SDCL/actions/runs/46703285972), rama `feature/lab-fix-vulnerabilidades`, `event: push`, `status: completed`, `conclusion: failure`. Duración del run: 17:27:07Z → 17:27:37Z (30 s).

| Job | Conclusión | Detalle real |
| :--- | :--- | :--- |
| `SAST (Semgrep)` | ✅ `success` | 0 hallazgos (modo main/fix); artefacto `semgrep-report` (2 783 bytes) publicado |
| `Detekt, tests y cobertura` | ❌ `failure` | Falló el paso **`Run android-actions/setup-android@v3`**; los pasos de SDK, Gradle, detekt y tests quedaron `skipped` |
| `APK (vulnerable + segura)` | ⏭ `skipped` | No se ejecutó porque `needs` incluía el job fallido |

> No se inventó el motivo: la API expone el paso fallido, pero los logs completos requieren autenticación (`403`/_login_). La corrección aplicada sustituye esa action por `sdkmanager` del SDK preinstalado del runner y actualiza `actions/setup-java` a v5. Queda pendiente verificar el re-run.

## Sobre la rama vulnerable

`feature/lab-vulnerabilidades` está en `9a3ea81` y **no contiene** `.github/workflows/devsecops.yml` (verificado con `git ls-tree`). Por tanto, hoy solo existe el run verde de la rama de parches: **todavía no hay un run rojo real** del laboratorio. Para obtenerlo hay que llevar el workflow a esa rama (por cherry-pick del commit de F7) y hacer push allí, o abrir un PR desde esa rama hacia una base que ya tenga el workflow.

F7 sigue 🟨 hasta que el re-run de la rama fix esté verde y se produzca la evidencia roja de la rama vulnerable. No se avanza a F8 sin esa verificación.
