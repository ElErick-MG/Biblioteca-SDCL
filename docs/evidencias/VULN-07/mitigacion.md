# VULN-07 — Mitigación (F5)

**Implementación segura:** `src/segura/AndroidManifest.xml`, `src/segura/res/xml/data_extraction_rules.xml`, `security/AppLogger.kt` y sus `actual`.

- `allowBackup="false"` + `dataExtractionRules` excluyendo root, database, sharedpref y external (cloud backup y device transfer).
- `AppLogger` es la única vía de log en código seguro; los mensajes son literales fijos y la implementación Android solo emite en `BuildConfig.DEBUG` (no-op en release). La implementación JVM es no-op.
- El código vulnerable conserva `Log.d("AUTH", ...)` con contraseña como material didáctico.

**Verificación real:** manifiesto fusionado segura release → `allowBackup="false"`, `dataExtractionRules="@xml/data_extraction_rules"`. ✅

Re-test con `adb logcat -s AUTH` / `adb backup` en F8 (sin dispositivo conectado al ejecutar F5).
