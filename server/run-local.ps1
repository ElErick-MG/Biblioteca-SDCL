<#
.SYNOPSIS
  Laboratorio local de BiblioSec SIN Docker: PostgreSQL portable + API segura + API vulnerable.

.DESCRIPTION
  Replica lo que hace docker-compose.yml:
    - un cluster PostgreSQL 16 propio (puerto 54330, solo 127.0.0.1);
    - una base y un rol SIN superusuario por API (igual que docker/initdb/01-roles-y-bases.sh);
    - API segura en 127.0.0.1:8080 y API vulnerable en 127.0.0.1:8081.
  Los secretos salen de server\.env (el mismo archivo que usa Compose).
  Usa el servidor de desarrollo de Flask: es solo para el laboratorio local (gunicorn no corre en Windows).

.EXAMPLE
  .\run-local.ps1 up            # inicializa (la primera vez) y arranca todo
  .\run-local.ps1 status
  .\run-local.ps1 up -AdbReverse   # ademas expone 8080/8081 al telefono por USB
  .\run-local.ps1 down
  .\run-local.ps1 reset         # apaga y BORRA los datos del laboratorio
#>
[CmdletBinding()]
param(
    [Parameter(Position = 0)][ValidateSet('up', 'down', 'status', 'reset')][string]$Accion = 'up',
    [string]$PgBin = 'C:\Daniel\tools\pgsql\bin',
    [int]$PuertoPg = 54330,
    [int]$PuertoSegura = 8080,
    [int]$PuertoVulnerable = 8081,
    # Para atacar desde Kali (VMware host-only VMnet1) poner la IP de ese adaptador, NUNCA 0.0.0.0.
    [string]$HostVulnerable = '127.0.0.1',
    [switch]$AdbReverse
)

$ErrorActionPreference = 'Stop'
$Raiz    = $PSScriptRoot
$Estado  = Join-Path $Raiz '.local'          # datos, logs y PIDs (ignorado por git)
$Datos   = Join-Path $Estado 'pgdata'
$Python  = Join-Path $Raiz '.venv\Scripts\python.exe'
$PgCtl   = Join-Path $PgBin 'pg_ctl.exe'
$Psql    = Join-Path $PgBin 'psql.exe'
$InitDb  = Join-Path $PgBin 'initdb.exe'

function Leer-Env {
    $ruta = Join-Path $Raiz '.env'
    if (-not (Test-Path $ruta)) { throw "Falta server\.env (copia .env.example y cambia los valores)." }
    $d = @{}
    foreach ($l in Get-Content $ruta -Encoding UTF8) {
        if ($l -match '^\s*([A-Z_]+)\s*=\s*(.+?)\s*$') { $d[$Matches[1]] = $Matches[2] }
    }
    foreach ($k in 'POSTGRES_PASSWORD', 'SEGURA_DB_PASSWORD', 'VULNERABLE_DB_PASSWORD', 'JWT_SECRET') {
        if (-not $d[$k]) { throw "Falta $k en server\.env" }
        if ($d[$k] -notmatch '^[A-Za-z0-9_-]+$') { throw "$k solo puede tener letras, numeros, - y _ (va dentro de DATABASE_URL)." }
    }
    $d
}

function Pg-Corre { & $PgCtl status -D $Datos *> $null; $LASTEXITCODE -eq 0 }

function Invoke-Psql([string]$Sql, [string]$Base = 'postgres', [string[]]$Vars = @()) {
    $env:PGPASSWORD = $script:Cfg.POSTGRES_PASSWORD
    try { $Sql | & $Psql -h 127.0.0.1 -p $PuertoPg -U postgres -d $Base -v ON_ERROR_STOP=1 -X -q -t -A @Vars -f - }
    finally { Remove-Item Env:\PGPASSWORD -ErrorAction SilentlyContinue }
}

function Esperar-Salud([int]$Puerto, [string]$HostApi, [string]$Modo) {
    for ($i = 0; $i -lt 40; $i++) {
        try {
            $r = Invoke-RestMethod -Uri "http://${HostApi}:$Puerto/health" -TimeoutSec 2
            if ($r.modo -eq $Modo) { return $true }
        } catch { }
        Start-Sleep -Milliseconds 500
    }
    $false
}

function Iniciar-Api([string]$Modo, [string]$HostApi, [int]$Puerto, [string]$Url) {
    $pidFile = Join-Path $Estado "api-$Modo.pid"
    if (Test-Path $pidFile) {
        $p = Get-Process -Id ([int](Get-Content $pidFile)) -ErrorAction SilentlyContinue
        if ($p) { Write-Host "  api-$Modo ya estaba arriba (PID $($p.Id))"; return }
    }
    $env:MODO = $Modo
    $env:DATABASE_URL = $Url
    if ($Modo -eq 'segura') { $env:JWT_SECRET = $script:Cfg.JWT_SECRET } else { Remove-Item Env:\JWT_SECRET -ErrorAction SilentlyContinue }
    $log = Join-Path $Estado "api-$Modo.log"
    $proc = Start-Process -FilePath $Python -WorkingDirectory $Raiz -PassThru -WindowStyle Hidden `
        -ArgumentList @('-m', 'flask', '--app', 'wsgi', 'run', '--host', $HostApi, '--port', $Puerto) `
        -RedirectStandardOutput $log -RedirectStandardError "$log.err"
    Set-Content -Path $pidFile -Value $proc.Id
    if (Esperar-Salud $Puerto $HostApi $Modo) { Write-Host "  api-$Modo OK en http://${HostApi}:$Puerto (PID $($proc.Id))" }
    else { throw "api-$Modo no respondio. Revisa $log.err" }
}

function Detener-Apis {
    foreach ($m in 'segura', 'vulnerable') {
        $pidFile = Join-Path $Estado "api-$m.pid"
        if (-not (Test-Path $pidFile)) { continue }
        $p = Get-Process -Id ([int](Get-Content $pidFile)) -ErrorAction SilentlyContinue
        # Solo detengo el proceso que yo arranque: debe ser el Python de .venv o el que lo lanzo.
        if ($p -and $p.ProcessName -match 'python') { Stop-Process -Id $p.Id -Force; Write-Host "  api-$m detenida" }
        Remove-Item $pidFile -Force
    }
}

function Subir {
    foreach ($f in $Python, $PgCtl, $Psql, $InitDb) { if (-not (Test-Path $f)) { throw "No existe $f" } }
    New-Item -ItemType Directory -Force -Path $Estado | Out-Null
    $script:Cfg = Leer-Env

    if (-not (Test-Path (Join-Path $Datos 'PG_VERSION'))) {
        Write-Host '== Inicializando cluster PostgreSQL (solo la primera vez)'
        $pw = Join-Path $Estado 'pw.tmp'
        Set-Content -Path $pw -Value $Cfg.POSTGRES_PASSWORD -NoNewline -Encoding ASCII
        try { & $InitDb -D $Datos -U postgres --auth=scram-sha-256 --pwfile=$pw -E UTF8 --locale=C | Out-Null }
        finally { Remove-Item $pw -Force -ErrorAction SilentlyContinue }
        if ($LASTEXITCODE -ne 0) { throw 'initdb fallo' }
    }
    if (-not (Pg-Corre)) {
        Write-Host "== Arrancando PostgreSQL en 127.0.0.1:$PuertoPg"
        # Start-Process (no pipe): postgres hereda el stdout y un "| Out-Null" nunca terminaria.
        $arr = Start-Process -FilePath $PgCtl -Wait -PassThru -WindowStyle Hidden `
            -ArgumentList @('start', '-D', "`"$Datos`"", '-o', "`"-p $PuertoPg -c listen_addresses=127.0.0.1`"", '-l', "`"$(Join-Path $Estado 'postgres.log')`"", '-w') `
            -RedirectStandardOutput (Join-Path $Estado 'pg_ctl.out') -RedirectStandardError (Join-Path $Estado 'pg_ctl.err')
        if ($arr.ExitCode -ne 0) { throw 'pg_ctl start fallo; revisa .local\postgres.log' }
    }

    if (-not (Invoke-Psql "SELECT 1 FROM pg_roles WHERE rolname = 'app_segura'")) {
        Write-Host '== Creando roles y bases (sin superusuario, una por API)'
        Invoke-Psql @'
CREATE ROLE app_segura LOGIN PASSWORD :'clave_segura';
CREATE ROLE app_vulnerable LOGIN PASSWORD :'clave_vulnerable';
CREATE DATABASE bibliosec_segura OWNER app_segura;
CREATE DATABASE bibliosec_vulnerable OWNER app_vulnerable;
REVOKE ALL ON DATABASE bibliosec_segura FROM PUBLIC;
REVOKE ALL ON DATABASE bibliosec_vulnerable FROM PUBLIC;
'@ -Vars @('-v', "clave_segura=$($Cfg.SEGURA_DB_PASSWORD)", '-v', "clave_vulnerable=$($Cfg.VULNERABLE_DB_PASSWORD)") | Out-Null
    }

    Write-Host '== Arrancando APIs'
    Iniciar-Api 'segura' '127.0.0.1' $PuertoSegura "postgresql://app_segura:$($Cfg.SEGURA_DB_PASSWORD)@127.0.0.1:$PuertoPg/bibliosec_segura"
    Iniciar-Api 'vulnerable' $HostVulnerable $PuertoVulnerable "postgresql://app_vulnerable:$($Cfg.VULNERABLE_DB_PASSWORD)@127.0.0.1:$PuertoPg/bibliosec_vulnerable"
    Remove-Item Env:\MODO, Env:\DATABASE_URL, Env:\JWT_SECRET -ErrorAction SilentlyContinue

    if ($AdbReverse) {
        $adb = Get-Command adb -ErrorAction SilentlyContinue
        if (-not $adb) { Write-Warning 'adb no esta en el PATH; omito adb reverse.' }
        else {
            foreach ($p in $PuertoSegura, $PuertoVulnerable) { & adb reverse "tcp:$p" "tcp:$p" | Out-Null }
            Write-Host "== adb reverse listo para $PuertoSegura y $PuertoVulnerable"
        }
    }
    if ($HostVulnerable -ne '127.0.0.1') {
        Write-Warning "La API vulnerable escucha en $HostVulnerable. Usa SOLO la IP del adaptador host-only de VMware y abre el firewall solo para esa subred."
    }
    Write-Host "`nListo. Segura: http://127.0.0.1:$PuertoSegura  Vulnerable: http://${HostVulnerable}:$PuertoVulnerable"
    Write-Host 'Emulador: 10.0.2.2.  Telefono USB: .\run-local.ps1 up -AdbReverse y compilar con apiUrl=http://127.0.0.1:<puerto>.'
}

function Bajar {
    Write-Host '== Deteniendo'
    Detener-Apis
    if (Test-Path (Join-Path $Datos 'PG_VERSION')) {
        if (Pg-Corre) { & $PgCtl stop -D $Datos -m fast | Out-Null; Write-Host '  postgres detenido' }
    }
    if (Get-Command adb -ErrorAction SilentlyContinue) {
        foreach ($p in $PuertoSegura, $PuertoVulnerable) { & adb reverse --remove "tcp:$p" 2>$null | Out-Null }
    }
}

function Ver-Estado {
    $pg = if ((Test-Path (Join-Path $Datos 'PG_VERSION')) -and (Pg-Corre)) { 'arriba' } else { 'abajo' }
    Write-Host "postgres : $pg (127.0.0.1:$PuertoPg)"
    foreach ($x in @(@('segura', '127.0.0.1', $PuertoSegura), @('vulnerable', $HostVulnerable, $PuertoVulnerable))) {
        try { $r = Invoke-RestMethod -Uri "http://$($x[1]):$($x[2])/health" -TimeoutSec 2; "{0,-10} : arriba ({1}) http://{2}:{3}" -f "api-$($x[0])", $r.modo, $x[1], $x[2] }
        catch { "{0,-10} : abajo" -f "api-$($x[0])" }
    }
}

switch ($Accion) {
    'up'     { Subir }
    'down'   { Bajar }
    'status' { Ver-Estado }
    'reset'  {
        Bajar
        if (Test-Path $Estado) { Remove-Item $Estado -Recurse -Force; Write-Host 'Datos del laboratorio borrados (.local).' }
    }
}
