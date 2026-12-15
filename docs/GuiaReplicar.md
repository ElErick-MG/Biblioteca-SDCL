# Guía para replicar BiblioSec

Pasos para que cualquier integrante del grupo levante el laboratorio en su PC, pruebe las dos apps y repita los ataques.

> **Regla del laboratorio:** los ataques se hacen **solo** contra tu propia PC (localhost), tu emulador o tu teléfono. La API **vulnerable** nunca se publica en internet ni se expone a la red.

---

## Camino corto (sin compilar)

Para usar las dos apps sin instalar JDK ni Android SDK:

1. **Levanta el servidor** (§3 y §4): clona el repositorio y luego
   - en Windows: `cd server` y `.\run-local.ps1 up`;
   - con Docker: `cd server`, `cp .env.example .env` (cambia los valores) y `docker compose up --build`.
2. **Descarga platform-tools** (trae `adb`): https://developer.android.com/tools/releases/platform-tools. Descomprímelo y abre una terminal en esa carpeta (o agrégala al PATH).
3. **Descarga las dos APK** del Release [v1.0-lab](https://github.com/ElErick-MG/Biblioteca-SDCL/releases/tag/v1.0-lab):
   - [`BiblioSec-vulnerable.apk`](https://github.com/ElErick-MG/Biblioteca-SDCL/releases/download/v1.0-lab/BiblioSec-vulnerable.apk)
   - [`BiblioSec-segura.apk`](https://github.com/ElErick-MG/Biblioteca-SDCL/releases/download/v1.0-lab/BiblioSec-segura.apk)
4. **Conecta el teléfono** con *Depuración USB* activada (en Xiaomi, también «Instalar vía USB»; ver §5.4) o abre un emulador, e instala:

   ```powershell
   adb install -r BiblioSec-vulnerable.apk
   adb install -r BiblioSec-segura.apk
   ```

5. **Redirige los puertos** para que el `127.0.0.1` del teléfono llegue a tu PC:

   ```powershell
   adb reverse tcp:8080 tcp:8080
   adb reverse tcp:8081 tcp:8081
   ```

   `adb reverse` se pierde al desconectar el cable: repítelo si reconectas.

Son APK **debug** que apuntan a `http://127.0.0.1:8080` (segura) y `http://127.0.0.1:8081` (vulnerable); sin `adb reverse` dicen que no hay conexión. Los usuarios de prueba están en §5.5.

---

## 1. Qué hay en el proyecto

| Parte | Carpeta | Qué es |
| :--- | :--- | :--- |
| App Android | `composeApp/` | Kotlin Multiplatform + Compose. Dos variantes instalables a la vez: **BiblioSec (VULN)** y **BiblioSec (SEGURA)** |
| API | `server/` | Python + Flask + PostgreSQL. Un mismo código con dos modos: segura (puerto 8080) y vulnerable (puerto 8081) |
| Documentación | `docs/` | Informe IEEE, matriz de riesgos, evidencias y reportes |
| CI/CD | `.github/workflows/devsecops.yml` | Pruebas y análisis en cada push |

La rama de trabajo es **`feature/lab-hibrido`**.

---

## 2. Qué instalar

| Herramienta | Para qué | Notas |
| :--- | :--- | :--- |
| Git | Clonar el repositorio | — |
| Python 3.10 o superior | Correr la API | En Windows marca «Add python.exe to PATH» al instalar |
| PostgreSQL 16 | Base de datos local | Instalador normal o el ZIP portable «binaries» de EnterpriseDB. **No hace falta** si usas Docker |
| JDK 17 | Compilar la app | Por ejemplo Eclipse Temurin 17 |
| Android SDK Command Line Tools | Compilar e instalar la app | No hace falta Android Studio (ver §5.1) |
| Docker (opcional) | Alternativa a Python + PostgreSQL | En Windows necesita Windows 10 22H2 o superior |

Si solo quieres atacar la API, basta con Git, Python y PostgreSQL (o Docker).

---

## 3. Clonar

```bash
git clone https://github.com/ElErick-MG/Biblioteca-SDCL.git
cd Biblioteca-SDCL
git checkout feature/lab-hibrido
```

---

## 4. Levantar el servidor

### 4.1 Windows, sin Docker (lo más simple)

En PowerShell:

```powershell
cd server
.\run-local.ps1 up
```

La primera vez el script:

- crea el entorno de Python (`server\.venv`) e instala las dependencias;
- crea `server\.env` con secretos aleatorios (no se sube al repositorio);
- inicializa PostgreSQL en el puerto 54330 con una base y un usuario por API;
- arranca la API segura en `127.0.0.1:8080` y la vulnerable en `127.0.0.1:8081`.

Si PostgreSQL no está en `C:\Program Files\PostgreSQL\16\bin` ni en el PATH, indica dónde está:

```powershell
.\run-local.ps1 up -PgBin C:\ruta\pgsql\bin
```

Otros comandos:

```powershell
.\run-local.ps1 status   # ver qué está corriendo
.\run-local.ps1 down     # apagar todo
.\run-local.ps1 reset    # apagar y BORRAR los datos del laboratorio
```

Si PowerShell no deja ejecutar el script, ábrelo así: `powershell -ExecutionPolicy Bypass -File .\run-local.ps1 up`.

### 4.2 Mac, Linux o con Docker

```bash
cd server
cp .env.example .env      # cambiar TODOS los valores (ver los comentarios del archivo)
docker compose up --build
```

### 4.3 Comprobar

```bash
curl http://127.0.0.1:8080/health   # {"estado":"ok","modo":"segura"}
curl http://127.0.0.1:8081/health   # {"estado":"ok","modo":"vulnerable"}
```

En PowerShell escribe **`curl.exe`** (con `.exe`): `curl` a secas es un alias de `Invoke-WebRequest` y no acepta las mismas opciones.

Los registros de las APIs quedan en `server/.local/` (Windows) o en `docker compose logs` (Docker).

---

## 5. La app Android

### 5.1 Preparar el Android SDK (una sola vez)

1. Descarga las *Command line tools* desde https://developer.android.com/studio#command-tools.
2. Descomprímelas para que quede `<SDK>/cmdline-tools/latest/bin/sdkmanager`. En Windows, `<SDK>` suele ser `%LOCALAPPDATA%\Android\Sdk`.
3. Instala lo necesario:

   ```bash
   sdkmanager --licenses
   sdkmanager "platform-tools" "platforms;android-36" "build-tools;36.0.0"
   ```

4. Crea `local.properties` en la raíz del repositorio con la ruta del SDK (en Windows, con barras dobles):

   ```properties
   sdk.dir=C\:\\Users\\TU_USUARIO\\AppData\\Local\\Android\\Sdk
   ```

### 5.2 Compilar

```bash
./gradlew assembleVulnerableDebug assembleSeguraDebug     # Windows: .\gradlew.bat ...
```

APK generadas:

- `composeApp/build/outputs/apk/vulnerable/debug/composeApp-vulnerable-debug.apk`
- `composeApp/build/outputs/apk/segura/debug/composeApp-segura-debug.apk`

**Sin compilar:** descarga las APK del Release [v1.0-lab](https://github.com/ElErick-MG/Biblioteca-SDCL/releases/tag/v1.0-lab) y sigue el «Camino corto» del inicio. (Los *Artifacts* `apks` de **Actions** apuntan al emulador, `10.0.2.2`, y no sirven para teléfono por USB.)

### 5.3 En un emulador

Las APK de depuración ya apuntan a `10.0.2.2`, que es tu PC vista desde el emulador.

```bash
sdkmanager "emulator" "system-images;android-30;default;x86_64"
avdmanager create avd -n BiblioSec -k "system-images;android-30;default;x86_64"
emulator -avd BiblioSec
```

En PCs con poca RAM funcionó bien una imagen sin Google APIs, con 2 núcleos y 1–1,5 GB de RAM. En Windows, el emulador necesita aceleración (AEHD o Windows Hypervisor Platform).

Con el emulador abierto y el servidor levantado:

```bash
adb install -r composeApp/build/outputs/apk/vulnerable/debug/composeApp-vulnerable-debug.apk
adb install -r composeApp/build/outputs/apk/segura/debug/composeApp-segura-debug.apk
```

### 5.4 En un teléfono por USB

1. Activa las *Opciones de desarrollador* y la *Depuración USB* en el teléfono, y conéctalo.
2. Levanta el servidor exponiendo los puertos al teléfono:

   ```powershell
   .\run-local.ps1 up -AdbReverse
   ```

   Con Docker: `adb reverse tcp:8080 tcp:8080` y `adb reverse tcp:8081 tcp:8081`.
3. Compila apuntando a `127.0.0.1` e instala:

   ```bash
   ./gradlew assembleVulnerableDebug assembleSeguraDebug \
     -Pbibliosec.apiUrl.seguraDebug=http://127.0.0.1:8080 \
     -Pbibliosec.apiUrl.vulnerable=http://127.0.0.1:8081
   adb install -r composeApp/build/outputs/apk/vulnerable/debug/composeApp-vulnerable-debug.apk
   adb install -r composeApp/build/outputs/apk/segura/debug/composeApp-segura-debug.apk
   ```

   En **PowerShell**, en una sola línea y con comillas (si no, PowerShell parte los `-P...` en el punto):

   ```powershell
   .\gradlew.bat assembleVulnerableDebug assembleSeguraDebug "-Pbibliosec.apiUrl.seguraDebug=http://127.0.0.1:8080" "-Pbibliosec.apiUrl.vulnerable=http://127.0.0.1:8081"
   ```

`adb reverse` se pierde al desconectar el cable: repítelo si reconectas.

> **Xiaomi / Redmi / POCO:** además de la *Depuración USB*, activa **«Instalar vía USB»** en *Opciones de desarrollador* (pide iniciar sesión con la cuenta Mi y a veces tener la SIM puesta). Sin eso, `adb install` falla con `INSTALL_FAILED_USER_RESTRICTED`.

### 5.5 Usuarios de prueba (solo laboratorio)

| Usuario | Contraseña | Rol |
| :--- | :--- | :--- |
| `lector1` | `lector123` | LECTOR |
| `lector2` | `lector456` | LECTOR |
| `biblio1` | `admin123` | BIBLIOTECARIO |

---

## 6. (Opcional) La API segura en Render y la firma de la release

No hace falta para el laboratorio: el «Camino corto» y las §4–§5 funcionan solo con tu PC.

La API **segura** está publicada en https://bibliosec-api.onrender.com, con su propia base de datos. La vulnerable no está en internet.

- Comprobar: `curl https://bibliosec-api.onrender.com/health`.
- Es el plan gratuito: si nadie la usa un rato se duerme, y la primera petición puede tardar cerca de un minuto.
- La APK que la usa es la **segura release**: `./gradlew assembleSeguraRelease`. Se firma sola si existe `keystore.properties` (ver §6.1); sin ese archivo sale `...-release-unsigned.apk`, que no se instala pero sirve para `jadx`.
- La cuenta de Render es de un integrante del grupo. Para publicar una copia propia, sigue «Despliegue en Render» en [`server/README.md`](../server/README.md).

### 6.1 (Opcional) Firmar la APK release

La clave **no** está en el repo (`.gitignore` excluye `keystore.properties`, `*.jks` y `*.keystore`). Cada equipo crea la suya una vez:

```powershell
keytool -genkeypair -keystore C:\ruta\segura\bibliosec-release.jks -storetype PKCS12 `
  -alias bibliosec -keyalg RSA -keysize 3072 -validity 10000 `
  -dname "CN=BiblioSec, OU=Software Seguro, O=EPN, C=EC"
```

(`keytool` viene con el JDK 17, en su carpeta `bin`; pide la contraseña.) Luego crea `keystore.properties` en la raíz del repo:

```properties
storeFile=C:/ruta/segura/bibliosec-release.jks
storePassword=<la contraseña>
keyAlias=bibliosec
keyPassword=<la contraseña>
```

Con eso, `./gradlew assembleSeguraRelease assembleVulnerableRelease` genera `composeApp-segura-release.apk` y `composeApp-vulnerable-release.apk` firmadas, que se instalan con `adb install -r`. Para comprobar la firma: `apksigner verify --print-certs <apk>` (en `build-tools` del SDK). Guarda una copia de la clave: si se pierde, las APK nuevas no se instalan encima de las anteriores (hay que desinstalar primero).

---

## 7. Pruebas automatizadas

### 7.1 Servidor

Las pruebas crean y borran sus propias bases (`test_*`) y necesitan un PostgreSQL con un usuario que pueda crear bases. Lo más simple es un PostgreSQL temporal sin contraseña, solo en localhost:

```powershell
initdb -D C:\temp\pgtest -U postgres --auth=trust -E UTF8
pg_ctl -D C:\temp\pgtest -o "-p 54329 -h 127.0.0.1" -l C:\temp\pgtest.log start
cd server
$env:TEST_PG_URL = 'postgresql://postgres@127.0.0.1:54329'
.\.venv\Scripts\python.exe -m pytest
pg_ctl -D C:\temp\pgtest stop
```

(`initdb` y `pg_ctl` están en la carpeta `bin` de PostgreSQL.) Resultado esperado: **179 passed**.

### 7.2 App

```bash
./gradlew allTests detekt jacocoJvmTestReport
```

No necesita emulador ni servidor: usa una API simulada.

### 7.3 Análisis estático

```bash
cd server
bandit -r bibliosec_api -x bibliosec_api/vulnerable   # código seguro: 0 hallazgos
bandit -r bibliosec_api                               # incluye las 3 SQLi intencionales
```

---

## 8. Repetir los ataques

- **Contra la API** (sin teléfono): los ejemplos con `curl` están en [`server/README.md`](../server/README.md), sección «Rutas implementadas (parte 2)». Cada ataque funciona en el puerto 8081 y falla en el 8080. Las 179 pruebas automatizan todos los casos; el resumen por vulnerabilidad está en [`evidencias/api/README.md`](evidencias/api/README.md).
- **En la app:** login con inyección SQL, búsqueda de libros restringidos, préstamo con días inválidos, reseña con HTML, acceso al panel de administrador sin rol. El detalle de cada vulnerabilidad está en [`evidencias/`](evidencias/) y en la [matriz](matriz-seguridad.md).
- **En el teléfono** (VULN-05 y VULN-07): `adb logcat -s AUTH` muestra credenciales en la app vulnerable; `adb shell run-as ec.edu.bibliosec.vulnerable cat shared_prefs/session.xml` muestra la sesión sin cifrar.
- **Ingeniería inversa** (VULN-08): con [jadx](https://github.com/skylot/jadx/releases) 1.5.7:

  ```bash
  jadx -d out_vuln composeApp/build/outputs/apk/vulnerable/debug/composeApp-vulnerable-debug.apk
  jadx -d out_seg  composeApp/build/outputs/apk/segura/release/composeApp-segura-release.apk
  ```

  (Sin `keystore.properties`, el archivo se llama `composeApp-segura-release-unsigned.apk`.)

  En la vulnerable se leen las clases con su nombre; en la segura release casi todo está ofuscado. Resultados de referencia en [`evidencias/VULN-08/api/`](evidencias/VULN-08/api/README.md).

---

## 9. Problemas frecuentes

| Síntoma | Causa probable | Solución |
| :--- | :--- | :--- |
| `No encontre PostgreSQL (pg_ctl.exe)` | PostgreSQL fuera del PATH | `.\run-local.ps1 up -PgBin C:\ruta\bin` |
| Puerto 8080, 8081 o 54330 ocupado | Otro programa o una ejecución anterior | `.\run-local.ps1 down`, o cerrar el programa que lo usa |
| La app dice que no hay conexión | Servidor apagado, o APK compilada para otro destino | `.\run-local.ps1 status`; emulador → `10.0.2.2`; teléfono → `127.0.0.1` con `adb reverse` |
| `SDK location not found` al compilar | Falta `local.properties` | Ver §5.1 |
| La compilación se detiene por la URL de la API | La URL no cumple las reglas | La vulnerable solo admite localhost; la segura release solo `https` |
| `pytest` falla al conectar | `TEST_PG_URL` vacío o PostgreSQL de pruebas apagado | Ver §7.1 |
| La API de Render tarda o da error 502 | Se estaba despertando | Esperar un minuto y repetir |
