# VULN-04 — Mitigación (F5)

**Implementación segura:** `validation/Validators.kt`, `data/segura/PrestamoRepositorySegura.kt`, `ui/AppState.kt`.

- `dias` entero en `[1,15]`; `codigoEstudiante` con allowlist `^E\d{7}$`; observación/reseña ≤ 200 sin caracteres de control; ISBN con allowlist; copias > 0 y tope de 3 préstamos activos.
- Validación duplicada en casos de uso (mensaje en UI) y en repositorio (`require`/`IllegalArgumentException`).
- La UI segura muestra el error en `PrestamoScreen` (`error = state.mensaje`) y limita la observación a 200 caracteres.

**Re-test automático (JVM):**
- `SeguridadTest.segura rechaza dias codigo y observacion invalidos` ✅
- `SeguridadTest.segura acepta una solicitud valida` ✅
- `ValidatorsTest.dias acepta solo el rango 1 a 15` ✅
- `ValidatorsTest.codigo de estudiante exige formato E mas 7 digitos` ✅
- `ValidatorsTest.observacion limita longitud y caracteres de control` ✅

> No se añadieron `CHECK` en BD: habrían impedido la demo de días inválidos en el flavor vulnerable, que debe conservarse (regla 7 de AGENTS.md).
