# VULN-09 — Mitigación (F5)

**Implementación segura:** `security/AccessPolicy.kt` + `data/segura/Autorizacion.kt` + repositorios seguros + `ui/AppState.kt` + `App.kt`.

RBAC en **tres capas**:

1. **Navegación:** `App.kt` usa `AccessPolicy.puede(rol, VER_ADMIN)` en el flavor segura.
2. **Casos de uso:** `AppState.abrirAdmin/aprobar/rechazar/devolver/registrarLibro` pasan por `denegarSiCorresponde`.
3. **Repositorio:** `PrestamoRepositorySegura.actualizarEstado` y `LibroRepositorySegura.registrar` exigen el rol; `rolDeBD` lo lee de la BD por `userId` (nunca de prefs editables).

`Accion` cubre BUSCAR, SOLICITAR_PRESTAMO, AGREGAR_RESENA, VER_ADMIN, APROBAR_PRESTAMO, REGISTRAR_LIBRO, MARCAR_DEVOLUCION y VER_RESTRINGIDOS.

**Re-test automático (JVM):**
- `AccessPolicyTest.*` ✅ (3 tests: matriz rol × acción y excepción)
- `SeguridadTest.segura impide que un lector ejecute acciones de bibliotecario` ✅
- `SeguridadTest.segura permite acciones admin al bibliotecario` ✅
- `SeguridadTest.AppState segura bloquea login admin de lector y valida el formulario` ✅

El flavor vulnerable conserva `AccesoVulnerable` y `loginAdmin` sin rol: el payload `' OR '1'='1' --` sigue abriendo el panel.
