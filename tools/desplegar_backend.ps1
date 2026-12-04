<#
.SYNOPSIS
    Sube y despliega el jar del backend en la EC2 (systemd syncpass-api).

.EXAMPLE
    .\desplegar_backend.ps1 -Key "C:\ruta\miclaveweb.pem" `
        -Target "ec2-user@ec2-100-54-238-151.compute-1.amazonaws.com" `
        -Jar "D:\proye5.0-syncpass\fs2-api-main\build\libs\cursos-0.0.1-SNAPSHOT.jar"

.NOTES
    El jar se sube como ~/cursos-0.0.1-SNAPSHOT.jar.new y el script
    tools/desplegar_backend.sh hace el resto (hash, backup, swap, reinicio).
#>
param(
    [Parameter(Mandatory = $true)][string]$Key,
    [Parameter(Mandatory = $true)][string]$Target,
    [Parameter(Mandatory = $true)][string]$Jar,
    [string]$RemoteJar = "cursos-0.0.1-SNAPSHOT.jar"
)

$ErrorActionPreference = "Stop"
$dir = Split-Path -Parent $MyInvocation.MyCommand.Path
$script = Join-Path $dir "desplegar_backend.sh"

if (-not (Test-Path $Jar)) { throw "No encuentro el jar: $Jar" }
if (-not (Test-Path $script)) { throw "No encuentro el script: $script" }

$opciones = @("-i", $Key, "-o", "StrictHostKeyChecking=no", "-o", "ConnectTimeout=25")

Write-Host "1) Subiendo jar y script a $Target ..." -ForegroundColor Cyan
& scp @opciones "$Jar" "${Target}:~/$RemoteJar.new"
if ($LASTEXITCODE -ne 0) { throw "scp del jar fallo (codigo $LASTEXITCODE)" }
& scp @opciones "$script" "${Target}:~/desplegar_backend.sh"
if ($LASTEXITCODE -ne 0) { throw "scp del script fallo (codigo $LASTEXITCODE)" }

Write-Host "2) Desplegando ..." -ForegroundColor Cyan
& ssh @opciones $Target "chmod +x ~/desplegar_backend.sh && JAR=~/$RemoteJar bash ~/desplegar_backend.sh"
if ($LASTEXITCODE -ne 0) { throw "El despliegue fallo (codigo $LASTEXITCODE)" }

Write-Host "3) Desplegado. Verifica los endpoints por el gateway:" -ForegroundColor Green
Write-Host '   curl -s -H "Authorization: Bearer <token>" https://<api-gateway>/api/supabase/docentes'
