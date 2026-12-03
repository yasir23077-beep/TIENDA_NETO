$ErrorActionPreference = 'Stop'
$bridgeRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$aximp = 'C:\Program Files (x86)\Microsoft SDKs\Windows\v10.0A\bin\NETFX 4.8 Tools\AxImp.exe'
$csc = 'C:\Windows\Microsoft.NET\Framework\v4.0.30319\csc.exe'
$ocx = Join-Path $env:WINDIR 'SysWOW64\biokey.ocx'
if (-not (Test-Path $ocx)) { throw "No se encontró $ocx. Instala el SDK ZKFinger antes de compilar." }
if (-not (Test-Path $aximp)) { throw 'Falta AxImp de Windows SDK/.NET Framework 4.8.' }
if (-not (Test-Path $csc)) { throw 'Falta el compilador de .NET Framework.' }
Push-Location $bridgeRoot
try {
    Remove-Item '.\ZKFPEngXControl.dll', '.\AxZKFPEngXControl.dll' -Force -ErrorAction SilentlyContinue
    & $aximp $ocx
    if ($LASTEXITCODE -ne 0) { throw 'AxImp no pudo generar las envolturas del control ActiveX.' }
    & $csc /nologo /target:winexe /platform:x86 /optimize+ `
        /reference:System.Windows.Forms.dll /reference:System.Drawing.dll `
        /reference:System.Web.Extensions.dll /reference:System.Security.dll `
        /reference:ZKFPEngXControl.dll /reference:AxZKFPEngXControl.dll `
        /out:NETOFingerprintBridge.exe BiometriaLocal.cs
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo compilar el conector.' }
    Write-Host 'Conector compilado en fingerprint-bridge\NETOFingerprintBridge.exe'
} finally { Pop-Location }
