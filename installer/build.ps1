#requires -Version 5.1
# Genera installer\output\CarWashApi-Setup.exe a partir de la API y la base de esquema.
# Requisitos en esta maquina: .NET SDK 9 e Inno Setup 6 (winget install JRSoftware.InnoSetup).
param(
    [string] $ApiPath = (Join-Path (Split-Path (Split-Path $PSScriptRoot -Parent) -Parent) 'CarWashApi'),
    [string] $SchemaDb = "$PSScriptRoot\CarWash.schema.db"
)
$ErrorActionPreference = 'Stop'
$apiProject = Join-Path $ApiPath 'Carwash.API.csproj'
if (-not (Test-Path $apiProject)) { throw "No se encontro el proyecto API: $apiProject" }
$staging = "$PSScriptRoot\staging\api"
if (Test-Path $staging) { Remove-Item $staging -Recurse -Force }
dotnet publish $apiProject -c Release -r win-x64 --self-contained true -p:PublishReadyToRun=true -o $staging
if ($LASTEXITCODE) { throw 'Fallo dotnet publish' }

# La API publicada puede arrastrar su carpeta publish anterior y su appsettings con secretos.
Remove-Item "$staging\publish" -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item "$staging\appsettings.Development.json" -Force -ErrorAction SilentlyContinue
Copy-Item "$PSScriptRoot\appsettings.json" "$staging\appsettings.json" -Force

# Sembrador del usuario inicial: comparte el runtime autocontenido de la API.
dotnet publish "$PSScriptRoot\seeder\CarWashSeeder.csproj" -c Release -r win-x64 --self-contained true -o $staging
if ($LASTEXITCODE) { throw 'Fallo dotnet publish del sembrador' }
$leaks = Get-ChildItem $staging -Recurse -Filter *.json | Select-String -Pattern '"Password"\s*:\s*"[^"]+"'
if ($leaks) { throw "Se encontraron credenciales en: $($leaks.Path -join ', ')" }
if (-not (Test-Path $SchemaDb)) { throw "Falta la base de esquema: $SchemaDb" }

$agentStaging = "$PSScriptRoot\staging\agent"
$agentRuntimeStaging = Join-Path $agentStaging 'runtime'
$agentSetupStaging = Join-Path $agentStaging 'setup'
if (Test-Path $agentStaging) { Remove-Item $agentStaging -Recurse -Force }
dotnet publish "$ApiPath\Carwash.PrintAgent\Carwash.PrintAgent.csproj" -c Release -r win-x64 --self-contained true -p:PublishReadyToRun=true -o $agentRuntimeStaging
if ($LASTEXITCODE) { throw 'Fallo dotnet publish del agente de impresion' }
dotnet publish "$ApiPath\Carwash.PrintAgent.Setup\Carwash.PrintAgent.Setup.csproj" -c Release -r win-x64 --self-contained true -p:PublishReadyToRun=true -o $agentSetupStaging
if ($LASTEXITCODE) { throw 'Fallo dotnet publish del configurador del agente' }

$iscc = @("$env:LOCALAPPDATA\Programs\Inno Setup 6\ISCC.exe", "${env:ProgramFiles(x86)}\Inno Setup 6\ISCC.exe") |
    Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $iscc) { throw 'Inno Setup 6 no esta instalado.' }
& $iscc "$PSScriptRoot\CarWashApi.iss"
if ($LASTEXITCODE) { throw 'Fallo ISCC para el instalador API' }
& $iscc "$PSScriptRoot\CarWashPrintAgent.iss"
if ($LASTEXITCODE) { throw 'Fallo ISCC para el instalador del agente' }
Write-Host "Instalador API: $PSScriptRoot\output\CarWashApi-Setup.exe"
Write-Host "Instalador agente: $PSScriptRoot\output\CarWashPrintAgent-Setup.exe"
