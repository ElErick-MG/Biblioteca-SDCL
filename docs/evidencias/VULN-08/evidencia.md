# VULN-08 — Ingeniería inversa: comparativa jadx

**Estado:** ✅ Verificada en F8 (01/12/2026).

## Herramienta real

`jadx 1.5.7` instalado en `D:\erick\Documents\jadx-1.5.7\bin\jadx.bat`.

## Comandos ejecutados

```powershell
# Vulnerable (debug, sin R8)
jadx -q -d docs\evidencias\VULN-08\out_vuln `
  composeApp\build\outputs\apk\vulnerable\debug\composeApp-vulnerable-debug.apk
# → EXIT=3 (jadx reportó errores parciales de descompilación, pero exportó 8 333 archivos)

# Segura (release, R8 activo)
jadx -q -d docs\evidencias\VULN-08\out_segura `
  composeApp\build\outputs\apk\segura\release\composeApp-segura-release-unsigned.apk
# → EXIT=3 (ídem; exportó 2 975 archivos)
```

`EXIT=3` se documenta tal cual: jadx terminó con incidencias parciales en algunas clases, pero los `sources/` se generaron y sirven para la comparativa.

## Resultado real

| APK | Archivos descompilados | Nombres de clases | Tamaño APK |
| :--- | ---: | :--- | ---: |
| `vulnerable-debug` | 8 333 | `AuthRepositoryVulnerable.java`, `LibroRepositoryVulnerable.java`, `AccesoVulnerable.java`, `ValidacionVulnerable.java`, … | 12 717 891 bytes |
| `segura-release` (R8) | 2 975 | `ec/edu/bibliosec/db/b.java`, `c.java`, `d.java`, `e.java`, `f.java`, `i.java`… **sin paquete `vulnerable`** | 1 336 177 bytes |

Muestras versionadas: [`muestra_vuln/`](muestra_vuln/) y [`muestra_segura/`](muestra_segura/).
Salidas completas comprimidas: [`out_vuln.zip`](out_vuln.zip) (14,5 MB) y [`out_segura.zip`](out_segura.zip) (2,6 MB).

## MobSF comparativo (F8)

| APK | Puntaje | High | Warning | Info |
| :--- | ---: | ---: | ---: | ---: |
| vulnerable-debug | **49** | 5 | 5 | 2 |
| segura-debug | **57** | 3 | 5 | 2 |
| segura-release (R8) | **69** | 1 | 5 | 1 |

Reportes: [`mobsf-f8-vulnerable.pdf`](../../reportes/mobsf-f8-vulnerable.pdf), [`mobsf-f8-segura_debug.pdf`](../../reportes/mobsf-f8-segura_debug.pdf) y [`mobsf-f8-segura_release.pdf`](../../reportes/mobsf-f8-segura_release.pdf), con sus respectivos `-scan.json`.

**Conclusión:** el flavor vulnerable conserva código legible y demostrable (material didáctico); el flavor segura elimina el paquete vulnerable, ofusca el resto con R8 y eleva el puntaje MobSF de 49 a 69. Riesgo residual asignado: **6 (Bajo)**, porque la ofuscación dificulta pero no impide la ingeniería inversa.
