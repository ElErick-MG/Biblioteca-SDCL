# VULN-05 — Mitigación (F5)

**Implementación segura:** `security/PasswordHasher.kt`, `security/SessionStore.kt`, `androidMain/.../security/SessionStoreActual.kt`, `data/segura/AuthRepositorySegura.kt`.

- Contraseñas sembradas como hash PBKDF2WithHmacSHA256 (120 000 iteraciones, salt aleatorio de 16 bytes, formato `iter:saltB64:hashB64`) cuando `secureMode=true`.
- Comparación con `MessageDigest.isEqual` (tiempo constante).
- Sesión en **`EncryptedSharedPreferences`** (MasterKey AES256_GCM en Android Keystore; claves AES256_SIV y valores AES256_GCM).
- `DatosSesion` contiene **solo** `userId`, `rol` y `expiraEn`: nunca contraseña ni username. Expiración de 30 min.

**Re-test automático (JVM):**
- `PasswordHasherTest.*` ✅ (2 tests)
- `SeguridadTest.segura autentica credenciales reales guardando solo userId rol y expiracion` ✅
- `SeguridadTest.la sesion expirada no es vigente` ✅

Pendiente en F8: `adb shell run-as ec.edu.bibliosec.segura cat shared_prefs/...` (sin dispositivo conectado al ejecutar F5).
