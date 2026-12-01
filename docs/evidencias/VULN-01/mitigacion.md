# VULN-01 — Mitigación (F5)

**Implementación segura:** `data/segura/AuthRepositorySegura.kt`.

- Consulta parametrizada `loginSeguro(username)`; la contraseña **no** viaja en SQL.
- `Validators.username` rechaza comillas y operadores antes de consultar.
- `PasswordHasher.verify` (PBKDF2WithHmacSHA256, 120 000 iteraciones) compara en tiempo constante.
- Mensaje de error genérico y bloqueo temporal de 30 s tras 5 intentos.
- Inyectada solo en el flavor segura por `di/ServiceLocator.kt`.

**Re-test automático (JVM):**
- `SeguridadTest.segura rechaza el payload OR 1=1 en login` ✅
- `SeguridadTest.segura rechaza el payload biblio1 comentario sin contrasena` ✅
- `SeguridadTest.segura autentica credenciales reales...` ✅
- `SeguridadTest.segura rechaza contrasena incorrecta` ✅

El re-test manual sobre APK y MobSF comparativo corresponden a F8.
