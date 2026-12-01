# MobSF — ejecución real (F4)

**Estado:** ✅ Ejecutado el 25/11/2026 sobre ambos APK.

## Levantamiento del contenedor

```powershell
docker run -d --name bibliosec-mobsf -p 8000:8000 `
  -e MOBSF_API_KEY=bibliosec_mobsf_f4_2026 `
  opensecurity/mobile-security-framework-mobsf:latest
# http://localhost:8000  (credenciales por defecto: mobsf / mobsf)
```

MobSF v4.6.9, healthcheck `healthy` tras ~25 s.

## Comandos REST utilizados

```bash
# vulnerable
curl -X POST http://localhost:8000/api/v1/upload -H "Authorization: bibliosec_mobsf_f4_2026" \
  -F "file=@composeApp/build/outputs/apk/vulnerable/debug/composeApp-vulnerable-debug.apk"
# → hash 1fa1ae1c2de829fbf4cd308255dcaab1

curl -X POST http://localhost:8000/api/v1/scan  -H "Authorization: bibliosec_mobsf_f4_2026" -d "hash=<hash>"
curl -X POST http://localhost:8000/api/v1/report_json -H "Authorization: bibliosec_mobsf_f4_2026" -d "hash=<hash>" -o mobsf-vulnerable.json
curl -X POST http://localhost:8000/api/v1/download_pdf  -H "Authorization: bibliosec_mobsf_f4_2026" -d "hash=<hash>" -o mobsf-vulnerable.pdf

# segura (mismo procedimiento)
# → hash 5e91d3b89f47e4769c91f8a0e7576236
```

## Resultados

| APK | Puntaje MobSF | High | Warning | Info | Reportes |
| :--- | :---: | :---: | :---: | :---: | :--- |
| `composeApp-vulnerable-debug.apk` | **50** | 5 | 4 | 2 | [`mobsf-vulnerable.json`](mobsf-vulnerable.json), [`mobsf-vulnerable.pdf`](mobsf-vulnerable.pdf) |
| `composeApp-segura-debug.apk` | **60** | 3 | 3 | 2 | [`mobsf-segura.json`](mobsf-segura.json), [`mobsf-segura.pdf`](mobsf-segura.pdf) |

### Hallazgos destacados del APK vulnerable

**High**
- Application signed with debug certificate
- Base config insegura: cleartext permitido para todos los dominios
- `android:usesCleartextTraffic=true`
- `android:debuggable=true`
- Debug configuration enabled en `BuildConfig.java`

**Warning**
- `minSdk=26` (Android 8.0)
- **Application Data can be Backed up (`allowBackup=true`)** → evidencia de VULN-07
- `ProfileInstallReceiver` exportado con permiso `DUMP`
- Hardcoded sensitive information en `AuthRepositoryVulnerable.java`, `DatosSesionVulnerable.java`, `db/Usuario.java` → evidencia de VULN-05

**Info**
- "The App logs information. Sensitive information should never be logged." → `LoggerVulnerableAndroidKt.java` → evidencia de VULN-07
- Uso de SQL Cipher en `AndroidSqliteDriver.java`

El APK **segura** de F4 ya no reportaba cleartext ni backup (sus high bajaron de 5 a 3), pero aún contenía el código vulnerable porque F5 todavía no se había implementado. La comparativa definitiva se repitió en F8 (ver abajo).

> MobSF ejecutó internamente **JADX** ("Decompiling APK to Java with JADX" en el log) y el JSON incluye el análisis de código decompilado. En F8 se exportó además `out/` de forma explícita con jadx 1.5.7 (ver `evidencias/VULN-08/`).

---

## F8 — re-scan definitivo (01/12/2026)

Contenedor `bibliosec-mobsf` activo (`healthy`, puerto 8000), MobSF v4.6.9, misma API key. Se repitió upload → scan → report_json → download_pdf sobre tres APK reales:

| APK | Hash MobSF | Puntaje | High | Warning | Info | Reporte |
| :--- | :--- | ---: | ---: | ---: | ---: | :--- |
| `vulnerable-debug` | `5e3ebb0b7453f13bd90e3073d0846d65` | **49** | 5 | 5 | 2 | [`mobsf-f8-vulnerable-scan.json`](mobsf-f8-vulnerable-scan.json), [PDF](mobsf-f8-vulnerable.pdf) |
| `segura-debug` | `8dd30b39fa024d36386e5ad85b527da1` | **57** | 3 | 5 | 2 | [`mobsf-f8-segura_debug-scan.json`](mobsf-f8-segura_debug-scan.json), [PDF](mobsf-f8-segura_debug.pdf) |
| `segura-release` (R8) | `e9cbe13df0587d0619c4ad5eb8d2b74b` | **69** | 1 | 5 | 1 | [`mobsf-f8-segura_release-scan.json`](mobsf-f8-segura_release-scan.json), [PDF](mobsf-f8-segura_release.pdf) |

El campo de puntaje se leyó de `appsec.security_score` en la respuesta real de `/api/v1/scan`; los conteos se tomaron de los arreglos `appsec.high/warning/info`.

Respecto a F4 (50 → 60), los nuevos builds incluyen dependencias y código de F5/F6: el vulnerable baja a 49 y el segura debug a 57 por avisos adicionales (p. ej. constantes cripto marcadas como *hardcoded secrets*). El release ofuscado sube a **69** y reduce los hallazgos *high* de 5 a 1. No se ocultan hallazgos: los PDF/JSON quedan como evidencia.

## Detener el servicio

```bash
docker stop bibliosec-mobsf
```
