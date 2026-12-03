# Conector local de huella ZKTeco

El conector ejecuta el ActiveX `biokey.ocx` en Windows (32 bits), recibe solicitudes solo desde el origen local de NETO y compara la lectura en el equipo. La plantilla se guarda cifrada con DPAPI para el usuario actual; no se envía a Docker ni a la API.

## Preparación

1. Instala el SDK ZKFinger y conecta el sensor.
2. Desde PowerShell **como administrador**, ejecuta `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\InstalarPermisoLocal.ps1` una sola vez para reservar el puerto local 8765.
3. En una terminal normal, ejecuta `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\Compilar.ps1`. El script genera las envolturas .NET desde `C:\Windows\SysWOW64\biokey.ocx` y compila el puente de 32 bits.
4. Ejecuta `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\Iniciar.ps1` y pulsa **Registrar huella en este equipo**. Registra el mismo dedo tres veces.
5. Deja el conector abierto mientras uses NETO en `http://localhost:5174`.

Las confirmaciones protegidas pedirán primero una lectura real y después seguirán exigiendo la contraseña que valida el backend. El botón de cancelar sigue disponible.

## Problemas

- Si el conector dice que no puede iniciar el sensor, cierra el Demo de ZKTeco y vuelve a abrir el conector: el sensor admite un programa a la vez.
- Si AxImp o el compilador no se encuentran, instala Windows SDK y .NET Framework 4.8 Developer Pack.
- Para borrar el registro local, cierra el conector y elimina `%LOCALAPPDATA%\NetoVentas\fingerprint.dat`.
- El registro biométrico queda ligado al usuario de Windows que lo creó; los demás usuarios de Windows deben registrar el dedo de nuevo.
