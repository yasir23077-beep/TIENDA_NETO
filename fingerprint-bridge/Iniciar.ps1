$ErrorActionPreference = 'Stop'
$bridgeRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$exe = Join-Path $bridgeRoot 'NETOFingerprintBridge.exe'
if (-not (Test-Path $exe)) { throw 'Primero compila el conector con Compilar.ps1.' }
Start-Process -FilePath $exe -WorkingDirectory $bridgeRoot
