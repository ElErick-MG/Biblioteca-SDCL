# VULN-02 — Mitigación (F5)

**Implementación segura:** `data/segura/LibroRepositorySegura.kt`.

- Usa `buscarLibrosSeguro(:q)` (SQLDelight parametrizado): el payload `%' OR restringido=1 --` se trata como texto literal.
- `Validators.busqueda` limita longitud a 60 y prohíbe caracteres de control, sin prohibir comillas (la parametrización ya las neutraliza).
- El filtro de libros restringidos se decide por **rol leído de BD** (`rolDeBD`), no por el parámetro de la UI.

**Re-test automático (JVM):**
- `SeguridadTest.segura no filtra libros restringidos con el payload del buscador` ✅
- `SeguridadTest.segura muestra restringidos solo al bibliotecario autenticado` ✅
- `ValidatorsTest.busqueda limita longitud pero permite texto con comillas` ✅
