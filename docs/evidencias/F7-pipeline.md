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

## Alcance pendiente

El workflow **no se ha ejecutado en GitHub Actions** desde este entorno (no se hizo push). Por eso no se afirma aquí un estado rojo/verde real en Actions ni un tiempo de ejecución: eso se confirma en F8 cuando se suba la rama y se descarguen los artefactos. F7 queda 🟨 *workflow creado y validado localmente*; no se avanza a F8 sin esa confirmación o sin instrucción explícita.
