# VULN-08 — `jadx` sobre las APK de la versión con API

> **Ejecutado:** 14/12/2026 con `jadx 1.5.7` (JDK 17), sobre APK compiladas ese mismo día en `feature/lab-hibrido`.
> **Comando:** `jadx -q -d <salida> <apk>`. `jadx` terminó con código 3 en ambas APK (incidencias parciales de descompilación), igual que en F8; las fuentes se generaron.

| APK | Tamaño | Archivos `.java` | Clases legibles de la app (`ec.edu.bibliosec`) |
| :--- | ---: | ---: | :--- |
| `composeApp-vulnerable-debug.apk` | 14 747 441 B | 9 802 | 91, con nombres reales ([`clases_app_vulnerable.txt`](clases_app_vulnerable.txt)) |
| `composeApp-segura-release-unsigned.apk` (R8) | 1 500 352 B | 3 336 | 2: `MainActivity` (punto de entrada que el manifiesto debe conservar) y `segura/R` |

**Vulnerable:** se leen el paquete `data.vulnerable` (`ClienteVulnerable`, `SesionSharedPrefsVulnerable`, `LoggerVulnerableAndroidKt`…), los nombres de métodos y la estructura del cliente. Muestras en [`muestra_vulnerable/`](muestra_vulnerable/).

**Segura release:** el resto del código queda en 248 paquetes raíz de una o dos letras (`a`, `a0`, `b`…; lista en [`paquetes_raiz_segura.txt`](paquetes_raiz_segura.txt)). `MainActivity` solo importa clases ofuscadas (`a2.f`, `d5.g1`…). Muestras en [`muestra_segura/`](muestra_segura/).

Las salidas completas no se versionan por su tamaño; se regeneran con el comando de arriba. La comparación de la versión anterior (BD local) sigue en [`../out_vuln.zip`](../out_vuln.zip) y [`../out_segura.zip`](../out_segura.zip).
