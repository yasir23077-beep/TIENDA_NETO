# Guía para entregar y ejecutar el proyecto con Docker

Esta guía permite clonar el repositorio y levantar el sistema en una computadora nueva. No se comparte una copia del contenedor: Docker Compose construye los servicios a partir del código y los archivos Docker del repositorio.

## Requisitos

- Windows 10/11 con Docker Desktop instalado y abierto.
- Git instalado para clonar el repositorio.
- Conexión a Internet la primera vez, para descargar las imágenes y dependencias de Docker.

## 1. Clonar el repositorio

Abre PowerShell y ejecuta:

```powershell
git clone --branch main https://github.com/yasir23077-beep/TIENDA_NETO.git
cd TIENDA_NETO
```

## 2. Crear la configuración local

Desde la carpeta del proyecto, copia la plantilla:

```powershell
Copy-Item .\.env.example .\.env
notepad .\.env
```

Reemplaza todos los valores `replace-with-...` por contraseñas locales. Usa claves diferentes para MariaDB y para cada cuenta demo. Guarda el archivo y no lo subas al repositorio; `.env` está ignorado por Git.

Las cuentas demo que puede crear el backend son `cajero`, `lider` y `encargado`; sus contraseñas iniciales se definen con `NETO_CAJERO_PASSWORD`, `NETO_LIDER_PASSWORD` y `NETO_ENCARGADO_PASSWORD` en `.env`. Para habilitarlas en una base nueva, conserva `NETO_DEMO_USERS_ENABLED=true`. Si una cuenta ya existe en la base, el backend conserva su contraseña guardada; cambiar `.env` no la restablece.

Si el profesor se conecta a la misma instancia y base de datos donde ya tienes tus cuentas, no necesita crear perfiles: inicia sesión con uno de los usuarios existentes y su contraseña vigente. En cambio, si clona y ejecuta el proyecto en su computadora, usará otra base de datos y tendrá que definir claves locales para las cuentas demo. La base y las contraseñas de tu computadora no se transfieren por Git. Comparte las credenciales necesarias por separado y no publiques `.env` ni contraseñas en el repositorio.

## 3. Construir y levantar el sistema

Comprueba que Docker Desktop esté iniciado. Desde la raíz del proyecto:

```powershell
docker compose up --build -d
docker compose ps
```

La primera construcción puede tardar varios minutos. Espera a que `database` aparezca como `healthy` y que `backend` y `frontend` estén ejecutándose.

Abre <http://localhost:5174> en la computadora que ejecuta Docker e inicia sesión con una cuenta demo. Esa dirección `localhost` no se puede abrir desde otra computadora.

## Datos que se cargan en una base nueva

Al iniciar con una base vacía, el proyecto crea automáticamente:

- 22 productos de ejemplo.
- 8 sucursales y existencias iniciales de demostración.
- 3 tickets ficticios en distintas sucursales y con diferentes formas de pago.
- Las cuentas demo habilitadas en `.env`.

Los tickets se cargan solo si la base aún no tiene ventas, por lo que reiniciar el backend no los duplica. Los datos son ficticios. El volumen de MariaDB vive en la computadora donde se ejecuta Docker; no se guarda en Git.

## 4. Consultar registros y detener el sistema

```powershell
docker compose logs -f backend
docker compose logs -f frontend
docker compose down
```

`docker compose down` detiene los contenedores y conserva los datos. **No uses `docker compose down -v` para la presentación**: elimina el volumen de MariaDB y borra las ventas y cambios guardados en esa computadora.

Para recibir cambios posteriores del repositorio, primero guarda cualquier trabajo local y luego ejecuta `git pull`; después reconstruye con `docker compose up --build -d`.

## Lector de código de barras, impresora y huella

- El lector de barras USB puede escribir en el campo Código de barras si funciona como teclado y el código coincide con el código del producto.
- La impresión usa el diálogo del navegador. En Destino elige la impresora física, no Adobe PDF, y selecciona el tamaño de rollo configurado para ella.
- La huella requiere el SDK ZK y el conector local de Windows. Sigue [la guía del conector](../fingerprint-bridge/LEEME.md). No se instala dentro de Docker y es opcional para mostrar el sistema en otra computadora.

## Lista para la entrega

1. Comparte el enlace del repositorio y esta guía.
2. Entrega también la presentación solicitada por el curso, con capturas del sistema y una explicación de los datos demo.
3. Proporciona al profesor las contraseñas demo de manera separada.
4. No compartas `.env`, archivos de huellas ni respaldos de una base con datos personales.
