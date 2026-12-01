# VULN-08 — Mitigación (F5)

**Implementación segura:** `composeApp/build.gradle.kts` (`isMinifyEnabled=true`, `isShrinkResources=true` en release) + `composeApp/proguard-rules.pro` ampliado.

- Reglas para SQLDelight, anotaciones de Compose y las anotaciones de compilación que Tink (transitiva de `security-crypto`) referencia pero no empaqueta (`com.google.errorprone.annotations.**`, `javax.annotation.**`).
- Se conserva `AccessDenegadoException` para no perder trazabilidad de RBAC.

**Verificación real:**
```bash
./gradlew assembleSeguraRelease   # BUILD SUCCESSFUL
```
APK generado: `composeApp/build/outputs/apk/segura/release/composeApp-segura-release-unsigned.apk` — **1 336 177 bytes** (debug: 12 685 128 bytes).

> La comparativa `jadx out/ vulnerable vs. segura` y MobSF sobre release se completan en F8; VULN-08 sigue 🟨 hasta entonces.
