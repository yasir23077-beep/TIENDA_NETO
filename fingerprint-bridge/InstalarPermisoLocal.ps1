$ErrorActionPreference = 'Stop'
$identity = [Security.Principal.WindowsIdentity]::GetCurrent().Name
& netsh http add urlacl url=http://127.0.0.1:8765/ user=$identity
if ($LASTEXITCODE -ne 0) { throw 'No se pudo reservar la URL local. Ejecuta esta ventana de PowerShell como administrador.' }
Write-Host "Permiso local agregado para $identity."
