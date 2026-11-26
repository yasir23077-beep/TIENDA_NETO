# Docker e inventario en Tienda Neto

## Guía técnica para presentación

Este documento describe la configuración Docker del proyecto y las funciones de inventario integradas con ventas. Las rutas de archivos son relativas a la raíz `TIENDA_NETO_SISTEMA`.

> Nota: esta guía describe la configuración del proyecto para desarrollo local. El archivo `.env` puede contener credenciales reales: no se publica ni se copia aquí.

## 1. Qué se implementó

El proyecto se ejecuta como tres servicios conectados en una red privada de Docker Compose:

| Servicio | Tecnología | Responsabilidad | Puerto visible en Windows |
|---|---|---|---|
| `frontend` | Nginx | Entrega la aplicación React compilada y reenvía las llamadas `/api/` | 5174 → 80 del contenedor |
| `backend` | Spring Boot sobre Java 25 | Expone la API, autentica usuarios, aplica reglas de ventas e inventario | 8081 → 8080 del contenedor |
| `database` | MariaDB 11.4 | Guarda usuarios, catálogo, ventas, existencias y movimientos | 3307 → 3306 del contenedor |

Al abrir `http://localhost:5174`, el navegador recibe la interfaz desde Nginx. Las peticiones a `/api/...` llegan al mismo origen del navegador y Nginx las pasa al backend. Spring Boot consulta MariaDB por la red interna de Compose. La base conserva sus datos en un volumen de Docker.

## 2. Archivos Docker y función de cada uno

### `compose.yaml`

Es el plano que describe cómo crear y conectar los servicios. Compose lee este archivo, construye las imágenes que tienen `build`, descarga las imágenes que tienen `image`, crea una red común y arranca los contenedores en el orden indicado.

#### Servicio `database`

- `image: mariadb:11.4`: utiliza MariaDB 11.4 como motor de base de datos.
- `MARIADB_DATABASE`, `MARIADB_USER`, `MARIADB_PASSWORD` y `MARIADB_ROOT_PASSWORD`: inicializan la base, el usuario de la aplicación y las claves. Los valores se inyectan desde `.env`; no se escriben en el archivo Compose.
- `ports: 3307:3306`: publica MariaDB en el puerto 3307 de la computadora y mantiene el puerto 3306 dentro del contenedor. Se eligió 3307 para convivir con instalaciones locales como XAMPP, que suelen ocupar 3306.
- `mariadb_data:/var/lib/mysql`: guarda los archivos de la base en un volumen nombrado. El ciclo de vida de los datos no depende del ciclo de vida del contenedor.
- `healthcheck`: comprueba que MariaDB acepte conexiones y que InnoDB haya inicializado. Evita que Spring arranque antes de que la base esté lista.
- `restart: unless-stopped`: reinicia el servicio si se detiene inesperadamente, excepto cuando el usuario lo para de manera explícita.

#### Servicio `backend`

- `build.context: .`: envía la raíz del repositorio como contexto para que el Dockerfile pueda copiar `servicioo/pom.xml` y `servicioo/src`.
- `dockerfile: servicioo/Dockerfile`: selecciona el archivo que construye la imagen del backend.
- Las variables `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` configuran Spring Boot sin modificar `application.properties`.
- En `DB_URL`, el host es `database:3306`. `database` es el nombre del servicio en la red Compose; desde un contenedor, `localhost` apuntaría a ese mismo contenedor y no a MariaDB.
- `FRONTEND_ORIGIN` informa el origen local de la interfaz. También se pasa el indicador de usuarios demo y las contraseñas iniciales por variables de entorno.
- `ports: 8081:8080`: permite depurar o consultar el backend desde Windows en 8081, mientras los demás contenedores lo llaman por `backend:8080`.
- `depends_on` con `condition: service_healthy`: espera a que MariaDB pase el control de salud antes de iniciar Spring Boot.

#### Servicio `frontend`

- Construye la imagen desde `fronted/Dockerfile`.
- Publica `5174:80`: el navegador usa `http://localhost:5174`; Nginx escucha el puerto 80 dentro del contenedor.
- Espera a que el contenedor del backend esté iniciado. El backend, a su vez, ya espera que la base esté saludable.

#### Volumen `mariadb_data`

Compose crea este volumen la primera vez y lo vuelve a montar al iniciar el proyecto. `docker compose down` elimina los contenedores y la red, pero conserva el volumen. `docker compose down -v` elimina también el volumen y borra los datos almacenados ahí.

### `servicioo/Dockerfile`

Construye y ejecuta el backend en dos etapas, patrón llamado *multi-stage build*:

1. `FROM maven:3.10.0-eclipse-temurin-25 AS build`: etapa de compilación con Maven y Java 25, la versión usada por el proyecto.
2. `WORKDIR /workspace`: fija el directorio de trabajo temporal.
3. Copia `pom.xml` y `src` desde la carpeta `servicioo`.
4. `RUN mvn -B -DskipTests package`: compila y empaqueta el JAR. `-DskipTests` evita ejecutar pruebas durante la construcción de esta imagen.
5. `FROM eclipse-temurin:25-jre`: comienza una etapa limpia de ejecución; incluye el runtime Java, sin el entorno de compilación Maven.
6. Crea el usuario de sistema `appuser` con UID 10001 y asigna el JAR a ese usuario. La aplicación no corre como administrador dentro del contenedor.
7. `EXPOSE 8080` documenta el puerto interno de Spring Boot.
8. `ENTRYPOINT` ejecuta el JAR al iniciar el contenedor.

La separación reduce herramientas y contenido innecesario en la imagen final y ayuda a limitar los privilegios del proceso.

### `fronted/Dockerfile`

También usa dos etapas:

1. `FROM node:22-alpine AS build`: usa Node.js para construir el frontend. Vite se ejecuta durante la compilación, no necesita el servidor de desarrollo para producción.
2. Copia `package.json` y `package-lock.json`; luego `npm ci` instala las versiones fijadas en el lockfile, con instalación reproducible.
3. Copia el resto de `fronted` y ejecuta `npm run build`. Vite genera los archivos estáticos en `dist`.
4. `FROM nginx:alpine`: etapa final ligera para servir esos archivos.
5. Copia la configuración Nginx y `dist` al directorio público del servidor.
6. Expone el puerto 80 interno.

El contenedor final del frontend no necesita Node ni las dependencias de desarrollo de React/Vite: entrega los archivos ya compilados.

### `fronted/nginx.conf`

- `listen 80` y `root /usr/share/nginx/html`: Nginx sirve el sitio compilado.
- `location /api/` configura un proxy hacia `http://backend:8080`. El nombre `backend` se resuelve dentro de la red Compose.
- Los encabezados `Host`, `X-Real-IP` y `X-Forwarded-*` conservan información de la solicitud original.
- `proxy_read_timeout 60s` permite esperar hasta 60 segundos una respuesta de API.
- `location /` usa `try_files ... /index.html`: las rutas de React se resuelven en la aplicación de una sola página, incluso al recargar una ruta interna.
- `server_tokens off` evita que Nginx anuncie su versión en las respuestas.

El proxy hace que interfaz y API se usen bajo el mismo origen `localhost:5174`. Esto simplifica las solicitudes del frontend y la gestión de cookies de sesión y protección CSRF. En el navegador se usa una ruta relativa como `/api/inventario`; el nombre `backend` solo existe para los contenedores de Docker.

### `.dockerignore`

Define qué no se envía al contexto durante `docker build`: `.git`, dependencias `node_modules`, resultados previos `dist` y `target`, cachés, registros, respaldos de trabajo y `.env`. Así las imágenes se construyen con el código fuente necesario, no arrastran artefactos del equipo y no reciben por accidente el archivo de secretos.

### `docker.env.example` y `.env`

`docker.env.example` es una plantilla versionable con nombres de variables y valores de ejemplo para desarrollo. Se copia a `.env` en la raíz; Docker Compose carga automáticamente ese archivo para sustituir las expresiones `${VARIABLE}` del YAML.

La plantilla incluye:

- Nombre de la base y usuario SQL.
- Claves de MariaDB y de las cuentas demo.
- Puertos publicados para MariaDB, backend y frontend.
- Indicador de habilitación de cuentas de demostración.

`.env` es la copia local editable y contiene los valores efectivos. No se debe subir al repositorio ni compartir con claves reales. La configuración de ejemplo habilita usuarios demo para facilitar el desarrollo; antes de usar la aplicación en un entorno compartido se deben establecer claves propias y revisar/desactivar las cuentas demo según corresponda.

### `servicioo/src/main/resources/application.properties`

Mantiene valores predeterminados para ejecutar backend directamente en la computadora. Las expresiones `${DB_URL:...}`, `${DB_USERNAME:...}`, `${DB_PASSWORD:...}` y otras permiten que Docker los reemplace mediante variables de entorno. Por eso hay dos modos: ejecución local (por defecto, MySQL/MariaDB en localhost) y ejecución Compose (variables apuntando al servicio `database`).

En Compose, el dialecto MariaDB, JPA/Hibernate y las entidades del proyecto siguen a cargo del mapeo objeto-relacional. `spring.jpa.hibernate.ddl-auto=update` permite que Hibernate actualice el esquema al iniciar según las entidades; conviene usar migraciones versionadas antes de un despliegue de producción. El contenedor de base de datos no instala Hibernate: Hibernate corre dentro del backend Spring Boot.

### `DOCKER.md`

Es la guía breve de operación incluida con el proyecto: requisitos, copia de plantilla, comando de inicio, direcciones locales, credenciales configurables, comandos útiles y advertencia sobre persistencia. Este documento amplía esa guía con la arquitectura interna y la relación con el inventario.

## 3. Variables, puertos y aislamiento

Los puertos tienen dos lados: `HOST:CONTENEDOR`. Por ejemplo, `5174:80` significa que Windows atiende en 5174 y entrega la conexión al puerto 80 del contenedor frontend. Dentro de Compose, los servicios usan sus nombres y puertos internos: `backend:8080` y `database:3306`.

Se eligieron puertos del host 5174, 8081 y 3307 para que Docker pueda convivir con ejecuciones locales comunes del proyecto en 5173, 8080 y 3306. Si un puerto alternativo también está ocupado, se puede cambiar su variable correspondiente en `.env`; no hay que cambiar el puerto interno de los contenedores.

La base dentro de Docker es independiente de la base local de XAMPP. Montar `mariadb_data` no importa datos anteriores automáticamente. Para migrar una base preexistente se requiere exportarla a un respaldo SQL e importarla explícitamente en MariaDB de Docker.

## 4. Cómo arrancar, revisar y detenerlo

Abre CMD o PowerShell en la raíz `TIENDA_NETO_SISTEMA`. Si usas CMD, el comando de copia equivalente es `copy docker.env.example .env`; en PowerShell es `Copy-Item .\docker.env.example .\.env`. Edita `.env` con valores locales propios antes de compartir el proyecto.

```powershell
# Construye frontend/backend si hace falta y deja los servicios en segundo plano
docker compose up --build -d

# Estado de servicios y healthcheck de MariaDB
docker compose ps

# Registros de backend, frontend o todos los servicios
docker compose logs -f backend
docker compose logs -f frontend
docker compose logs -f

# Apaga contenedores y red; conserva el volumen de la base
docker compose down
```

Direcciones de acceso:

- Interfaz: `http://localhost:5174`
- API directamente desde el host: `http://localhost:8081`
- MariaDB desde una herramienta local: host `localhost`, puerto `3307`

Para reconstruir después de modificar Dockerfiles o código:

```powershell
docker compose up --build -d
```

Para borrar los datos de la base Docker y crearla limpia se usa `docker compose down -v`; esa acción es destructiva para los datos de ese volumen. Un reinicio normal o `docker compose down` no borra dichos datos.

## 5. Funciones de inventario implementadas

### Consultar existencias por sucursal

En `fronted/src/presentacion/componentes/GestionInventario.jsx`, el componente:

- Permite elegir una sucursal y carga sus existencias.
- Presenta productos del catálogo, cantidades y estado: agotado (0), stock bajo (1 a 5) o disponible (más de 5).
- Cuenta los productos con cinco unidades o menos.
- Busca por código, nombre o categoría.
- Permite actualizar la consulta y exportar las filas filtradas a CSV usando `fronted/src/servicios/exportarCsv.js`.
- Muestra errores que devuelve la API.
- Presenta el formulario de movimiento solo a los perfiles que la interfaz considera habilitados para administrar.

La vista llama `fronted/src/servicios/servicioInventario.js`. `listarExistencias(sucursalId)` hace `GET /api/inventario?sucursalId=...`; `registrarMovimientoInventario(...)` hace `POST /api/inventario/movimientos` con JSON. El servicio aplica encabezados de sesión y, al registrar, envía la contraseña de confirmación por `X-Confirm-Password`. Si la API responde con error, `datosErrorApi` obtiene el mensaje para mostrarlo en pantalla.

`fronted/src/presentacion/Aplicacion.jsx` integra la pestaña, obtiene los datos compartidos de sucursales y sesión, presenta el diálogo de confirmación de contraseña y muestra el aviso después de guardar.

### Registrar entrada o salida manual

El formulario pide producto, sucursal activa, tipo (`ENTRADA` o `SALIDA`), cantidad positiva y un motivo opcional de hasta 240 caracteres. La interfaz solicita confirmación de contraseña antes de enviar el cambio.

En backend, `servicioo/src/main/java/com/tiendasneto/ventas/controlador/ControladorInventario.java` publica:

- `GET /api/inventario?sucursalId=...`: arma la lista de productos activos y existencia de esa sucursal; si un producto aún no tiene fila de existencia, muestra cero.
- `POST /api/inventario/movimientos`: valida el cuerpo, exige perfil `LIDER` o `ENCARGADO`, comprueba la contraseña confirmada, llama a la lógica de inventario, registra auditoría y devuelve la existencia actualizada del producto.

`SolicitudMovimientoInventario.java` valida que producto y sucursal existan en la solicitud, que el tipo no esté vacío, que la cantidad sea mayor que cero y que el motivo no exceda 240 caracteres.

### Capa de reglas y consistencia

`servicioo/src/main/java/com/tiendasneto/ventas/servicio/ServicioInventario.java` concentra las operaciones comunes:

- `ajustar`: acepta solo `ENTRADA`/`SALIDA`, valida producto y sucursal activos y aplica el aumento o disminución.
- `descontarVenta`: descuenta unidades durante una venta.
- `devolverVenta`: repone las unidades devueltas.
- `cancelarVenta`: devuelve al inventario las unidades pendientes de un ticket cancelado.
- `reponerVenta`: repone existencias durante el ajuste de una venta editada, antes de descontar el nuevo producto/cantidad.
- `aplicar`: calcula el nuevo saldo, rechaza una existencia negativa con conflicto, actualiza el saldo y crea el movimiento con tipo, cantidad, saldo resultante, usuario, motivo y fecha.

Las operaciones transaccionales permiten que los cambios relacionados se confirmen juntos; si la operación falla, Spring/JPA puede revertir la transacción en lugar de guardar un estado a medias.

### Persistencia y concurrencia

`modelo/Existencia.java` representa el saldo de un producto en una sucursal. Tiene una restricción única por `producto_id` y `sucursal_id`, evita dos filas de saldo para la misma combinación y usa `@Version` como control optimista de cambios.

`modelo/MovimientoInventario.java` representa el historial de cada modificación. El movimiento conserva el producto, sucursal, tipo, cantidad, saldo resultante, usuario, motivo y fecha. Esto permite rastrear por qué cambió la cantidad.

`repositorio/RepositorioExistencia.java` consulta existencias por sucursal y define `bloquear(...)` con `PESSIMISTIC_WRITE`. Ese bloqueo de fila serializa modificaciones concurrentes sobre el mismo producto y sucursal mientras corre la transacción, evitando que dos operaciones simultáneas lean el saldo antiguo y lo sobrescriban entre sí.

`repositorio/RepositorioMovimientoInventario.java` persiste los registros de movimientos con Spring Data JPA. Las clases de entidad se mapean a las tablas SQL de la base Docker a través de Hibernate/JPA, que forma parte del backend.

### Relación del inventario con ventas

`servicioo/src/main/java/com/tiendasneto/ventas/controlador/ControladorVenta.java` llama al servicio de inventario dentro de las operaciones de venta:

1. Crear una venta o ticket descuenta la cantidad de cada producto (`descontarVenta`). Si no hay existencia suficiente, el servicio rechaza la operación. Las líneas de venta se guardan en una transacción junto con los ajustes de stock.
2. Registrar devolución parcial o completa valida que la venta no esté cancelada y que no se devuelva más de lo pendiente. Repone unidades, actualiza la cantidad devuelta/estado y registra auditoría.
3. Cancelar un ticket registra el motivo, cambia el estado de las líneas y reintegra solo las piezas pendientes. Las piezas ya devueltas no se reponen por segunda vez.
4. Editar una venta activa repone el saldo anterior y descuenta el saldo del nuevo detalle. No permite editar ventas devueltas o canceladas.

La interfaz refleja estas acciones en `Aplicacion.jsx` y en las vistas de ventas. Los movimientos tienen tipos diferenciados (`VENTA`, `DEVOLUCION`, `CANCELACION`, `REVERSION`, `ENTRADA`, `SALIDA`), así el historial permite distinguir el origen del cambio.

### Roles y confirmación de contraseña

Las reglas del servidor se encuentran en `configuracion/ConfiguracionSeguridad.java` y también se anotan en el controlador. Consultar inventario está disponible para `CAJERO`, `LIDER` y `ENCARGADO`; registrar ajustes manuales, devolver o cancelar ventas requiere `LIDER` o `ENCARGADO`. Los permisos del navegador solo controlan lo que muestra la interfaz; el backend vuelve a validar los permisos para proteger la API.

Para el movimiento manual y algunas operaciones sensibles, `ServicioConfirmacionContrasena` comprueba la contraseña enviada en `X-Confirm-Password` contra la sesión autenticada. Un error 403 indica una falta de autoridad para esa ruta; una confirmación de contraseña ausente o inválida también puede impedir la operación según el manejador de seguridad. Para diagnosticar un caso concreto conviene revisar el cuerpo de respuesta y los logs del backend, además de confirmar el rol que realmente devuelve `/api/auth/me`.

## 6. Recorrido de una entrada de inventario con Docker

```text
Navegador (localhost:5174)
    │ formulario, sesión y confirmación
    ▼
Nginx (frontend:80)
    │ /api/inventario/movimientos → backend:8080
    ▼
ControladorInventario
    │ valida rol y contraseña
    ▼
ServicioInventario (@Transactional)
    │ bloquea saldo, calcula cambio y crea movimiento
    ▼
Repositorio JPA / Hibernate
    │ SQL a través de la red Compose
    ▼
MariaDB (database:3306) + volumen mariadb_data
```

El proceso es prácticamente el mismo para ventas: el controlador de ventas invoca `ServicioInventario` antes de guardar o actualizar las líneas; el servicio registra el saldo nuevo y el movimiento correspondiente en la base.

## 7. Por qué se eligieron estas piezas

- **Compose:** un solo comando describe y levanta servicios que dependen unos de otros; evita configurar a mano direcciones entre procesos.
- **Tres contenedores:** cada componente tiene una responsabilidad independiente. Se puede revisar el log o reconstruir frontend/backend por separado.
- **Red privada de Compose:** backend usa nombres de servicio estables (`database`, `backend`) en vez de direcciones IP efímeras.
- **Puertos alternativos del host:** permiten mantener activos servicios locales habituales.
- **Healthcheck de MariaDB:** distingue “contenedor iniciado” de “base lista para aceptar consultas”.
- **Volumen nombrado:** los datos de negocio sobreviven a la eliminación/recreación del contenedor de base.
- **Build multi-stage:** las herramientas para compilar no se incluyen en las imágenes finales.
- **Nginx delante del frontend:** sirve archivos estáticos y resuelve tanto el proxy a la API como las rutas de React.
- **Variables `.env`:** permiten cambiar contraseñas y puertos localmente sin codificarlos en la configuración versionada.
- **Transacciones y bloqueo de saldo:** mantienen coordinados stock, historial y venta, incluso con solicitudes simultáneas.
- **Auditoría e historial:** permiten identificar quién realizó el movimiento, cuándo, por qué y cuál fue el saldo resultante.

## 8. Archivos del inventario involucrados

| Archivo | Aporte |
|---|---|
| `fronted/src/presentacion/Aplicacion.jsx` | Integra pestaña de inventario, sesión, permisos, diálogos de contraseña, avisos y flujo de ventas/devoluciones/cancelaciones. |
| `fronted/src/presentacion/componentes/GestionInventario.jsx` | Selección de sucursal, consulta, búsqueda, niveles de stock, formulario de entradas/salidas, CSV y mensajes. |
| `fronted/src/servicios/servicioInventario.js` | Solicitudes HTTP para listar existencias y crear movimientos; usa encabezados de sesión. |
| `fronted/src/servicios/exportarCsv.js` | Genera el CSV de inventario filtrado. |
| `servicioo/src/main/java/com/tiendasneto/ventas/controlador/ControladorInventario.java` | Endpoints GET/POST; valida actor, rol, confirmación, auditoría y respuesta. |
| `.../servicio/ServicioInventario.java` | Reglas comunes para ajustes, ventas, devoluciones, cancelaciones y reversión. |
| `.../modelo/Existencia.java` | Entidad JPA con saldo por sucursal/producto, unicidad y versión. |
| `.../modelo/MovimientoInventario.java` | Entidad JPA que conserva el historial del cambio. |
| `.../repositorio/RepositorioExistencia.java` | Consultas y bloqueo pesimista de las filas de saldo. |
| `.../repositorio/RepositorioMovimientoInventario.java` | Persistencia del registro histórico mediante Spring Data JPA. |
| `.../transferencia/solicitud/SolicitudMovimientoInventario.java` | Forma de la solicitud y validaciones de datos. |
| `servicioo/src/main/java/com/tiendasneto/ventas/controlador/ControladorVenta.java` | Integra descuento de ventas, devoluciones, cancelaciones y edición con inventario. |
| `servicioo/src/main/java/com/tiendasneto/ventas/configuracion/ConfiguracionSeguridad.java` | Define los permisos por ruta y rol en servidor. |
| `servicioo/src/main/java/com/tiendasneto/ventas/servicio/ServicioConfirmacionContrasena.java` | Valida la reautenticación para acciones que requieren contraseña. |

## 9. Fuera del alcance de la configuración actual

- Docker Compose crea una base separada; no importa automáticamente la base de XAMPP.
- El entorno documentado es local/de desarrollo. Para producción se requieren secretos administrados, TLS, copias de seguridad, políticas de cuentas y revisión de `ddl-auto`.
- La construcción del backend indica `-DskipTests`; iniciar Docker no significa que se ejecutaron pruebas automatizadas.
- Nginx reenvía la API pero no reemplaza la autenticación o autorización implementadas en Spring Security.

## 10. Referencias oficiales

- [Docker Compose: orden de inicio y dependencias saludables](https://docs.docker.com/compose/how-tos/startup-order/)
- [Docker: construcción multi-stage](https://docs.docker.com/build/building/multi-stage/)
- [Docker Compose: volúmenes](https://docs.docker.com/engine/storage/volumes/)
- [Docker Compose: variables de entorno](https://docs.docker.com/compose/how-tos/environment-variables/variable-interpolation/)
- [MariaDB: healthcheck en Docker](https://mariadb.com/docs/server/server-management/automated-mariadb-deployment-and-administration/docker-and-mariadb/using-healthcheck-sh)
- [Vite: versiones de Node compatibles](https://vite.dev/guide/)
