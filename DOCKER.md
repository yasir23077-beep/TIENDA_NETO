# Ejecutar Tienda Neto con Docker

## Requisitos

- Docker Desktop instalado y en ejecucion con contenedores Linux habilitados.
- Windows PowerShell o CMD.
- Ejecutar los comandos desde la carpeta raiz `TIENDA_NETO_SISTEMA`, donde se encuentra `compose.yaml`.

## Mapa de archivos

- `compose.yaml`: declara los servicios, variables, puertos, red, orden de inicio y volumen de MariaDB.
- `docker.env.example`: plantilla comentada de variables. Sus claves son ejemplos para desarrollo y deben reemplazarse por claves locales propias.
- `.env`: copia local de la plantilla con valores efectivos. No se debe subir al repositorio.
- `.dockerignore`: excluye dependencias, artefactos, logs, repositorios Git y `.env` al construir imagenes.
- `servicioo/Dockerfile`: empaqueta Spring Boot en un JAR y crea una imagen Java de ejecucion.
- `fronted/Dockerfile`: instala dependencias, compila React/Vite y copia `dist` a una imagen Nginx.
- `fronted/nginx.conf`: sirve la interfaz, reenvia `/api/` a `backend:8080` y soporta las rutas de React.

## Preparar el entorno local

Desde la raiz `TIENDA_NETO_SISTEMA`, crea el archivo local de variables de entorno.

En PowerShell:

```powershell
Copy-Item .\docker.env.example .\.env
```

En CMD:

```bat
copy docker.env.example .env
```

Edita `.env` si necesitas cambiar claves o puertos. Compose sustituye las variables `${...}` de `compose.yaml` con estos valores. El archivo `.env` debe permanecer local y esta excluido del contexto Docker por `.dockerignore`.

## Construir e iniciar

```powershell
docker compose up --build -d
```

- `up` crea y arranca los servicios descritos en `compose.yaml`.
- `--build` compila las imagenes a partir de los Dockerfiles.
- `-d` deja los contenedores ejecutandose en segundo plano.
- Compose descarga las imagenes base que aun no estan disponibles localmente.
- MariaDB tiene una comprobacion de salud; Spring Boot espera a que esta pase antes de iniciar.

Abre la aplicacion en:

- Frontend: `http://localhost:5174`
- Backend: `http://localhost:8081`
- MariaDB desde herramientas locales: host `localhost`, puerto `3307`

Se usan puertos del host alternativos para no interferir con ejecuciones locales habituales en `5173`, `8080` y `3306`. Dentro de la red Docker, las aplicaciones usan `backend:8080` y `database:3306`.

## Cuentas locales iniciales

La plantilla permite inicializar cuentas demo `cajero`, `lider` y `encargado`. Las claves se configuran con `NETO_CAJERO_PASSWORD`, `NETO_LIDER_PASSWORD` y `NETO_ENCARGADO_PASSWORD` en `.env`. La opcion demo se habilita por defecto para desarrollo; revisa esta configuracion antes de compartir el entorno.

## Comandos utiles

```powershell
# Lista contenedores y muestra si MariaDB esta saludable.
docker compose ps

# Sigue los registros de Spring Boot.
docker compose logs -f backend

# Sigue los registros de Nginx.
docker compose logs -f frontend

# Detiene y elimina contenedores/red, conservando el volumen de la base.
docker compose down

# Reconstruye las imagenes y arranca servicios con el codigo actualizado.
docker compose up --build -d
```

Los datos se guardan en el volumen Docker `mariadb_data`. `docker compose down` lo conserva. `docker compose down -v` tambien elimina el volumen y borra los datos de esa base Docker; usalo unicamente si quieres reiniciar esa base desde cero.

## Como se conectan frontend, backend y base de datos

1. El navegador abre el frontend publicado por Nginx.
2. Las llamadas del frontend a `/api/...` conservan el mismo origen del navegador.
3. Nginx reenvia esas rutas a `http://backend:8080` dentro de la red Compose.
4. Spring Boot obtiene su URL y credenciales SQL de variables de entorno y conecta con `database:3306`.
5. Hibernate/JPA, que corre dentro del backend, consulta y actualiza MariaDB; el volumen guarda sus datos.

La conexion de Nginx a `backend:8080` usa el DNS interno de Docker y no es una direccion para abrir en el navegador. El mismo origen ayuda a conservar el flujo de sesion y CSRF configurado por la aplicacion.

El contenedor MariaDB usa una base nueva y separada de la instancia local de XAMPP. Los datos de XAMPP no se copian automaticamente; para migrarlos se debe exportar un respaldo SQL e importarlo de forma explicita.

## Cuidado con datos y claves

La plantilla `docker.env.example` contiene valores de ejemplo y no es un gestor de secretos. Cambia las claves antes de compartir o desplegar el entorno. No compartas `.env` ni lo agregues al control de versiones. La omision de `.env` del contexto Docker evita copiarlo a las imagenes, y la exclusion de Git debe comprobarse aparte en `.gitignore`.

La configuracion actual es para desarrollo local. Para produccion deben revisarse gestion de secretos, TLS, respaldos, cuentas demo, puertos expuestos y estrategia de migraciones de esquema.
