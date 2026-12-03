# Sistema de ventas NETO

Proyecto escolar de punto de venta para registrar ventas, administrar productos y sucursales y consultar existencias por tienda.


## Datos institucionales

| Dato | Información |
|---|---|
| Universidad | Universidad del Istmo |
| Campus | Ixtepec |
| Carrera | Licenciatura en Informatica |
| Materia | Tecnologias Web 2 |
| Profesor(a) | Florentino Ruiz |
| Semestre y grupo | Septimo 708|
| Proyecto | Sistema de ventas NETO |
| Repositorio | https://github.com/yasir23077-beep/TIENDA_NETO |
| Versión | En desarrollo |

## Descripción

Aplicación web para apoyar la operación de una tienda: registrar ventas por sucursal, seleccionar efectivo o tarjeta como forma de pago, consultar el historial y controlar inventario. Incluye catálogo de productos y sucursales, administración de usuarios y bitácora de auditoría. La opción de tarjeta registra el método indicado, pero no procesa pagos bancarios.

## Objetivos

### Objetivo general

Desarrollar un sistema web que centralice el registro de ventas y el control básico de inventario de varias sucursales.

### Objetivos específicos

- Registrar ventas de uno o varios productos y asociarlas con una sucursal.
- Guardar y consultar la forma de pago seleccionada.
- Administrar productos, precios y sucursales con permisos por perfil.
- Registrar entradas y salidas de inventario y mostrar las existencias por sucursal.
- Consultar ventas, exportar información y conservar acciones relevantes en una bitácora.

## Tecnologías

- **Backend:** Java 25, Spring Boot 4.1.1, Spring Security, Spring Data JPA, Bean Validation y Maven.
- **Frontend:** React 19.3.1, Vite 8.3.4 (versión fijada en el lockfile) y Bootstrap 5.3.8.
- **Base de datos:** MariaDB 11.4 en Docker Compose; el backend usa el controlador JDBC compatible.
- **Contenedores:** Docker Compose, Nginx y Node.js 22 para construir el frontend.

## Requisitos previos

La forma recomendada de iniciar el proyecto es con Docker Desktop y Docker Compose. Para trabajar sin contenedores se requiere Java 25, Maven (o el wrapper incluido), Node.js/npm y una instancia compatible de MySQL o MariaDB.

## Instalación y ejecución con Docker


```powershell
Copy-Item .\.env.example .\.env
```

Edita `.env` y sustituye cada valor `replace-with-...` por claves locales propias. No compartas ese archivo. Después ejecuta:

```powershell
docker compose up --build -d
docker compose ps
```

Abre el frontend en <http://localhost:5174>. La API se publica en el puerto 8081 y MariaDB en el 3307 por defecto. Los puertos se pueden cambiar desde `.env`.

Para ver los registros:

```powershell
docker compose logs -f backend
docker compose logs -f frontend
```

Para detener los contenedores sin borrar los datos de la base:

```powershell
docker compose down
```

El volumen de MariaDB es persistente. `docker compose down -v` borra ese volumen y sus datos; úsalo solo si deseas reiniciar la base local.

## Ejecución local sin Docker

1. Inicia MySQL/MariaDB y crea o usa `tienda_neto`.
2. Define `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `FRONTEND_ORIGIN` y, si usarás cuentas demo, las variables `NETO_*_PASSWORD`. No escribas claves reales en el historial del shell.
3. En `servicioo`, inicia Spring Boot con `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).
4. En otra terminal ejecuta:

   ```powershell
   cd fronted
   npm ci
   npm run dev -- --port 5173 --strictPort
   ```

5. Abre <http://localhost:5173>.

Las cuentas de demostración se crean únicamente si sus nombres de usuario aún no existen en la base. Cambiar las variables de entorno no cambia automáticamente contraseñas guardadas anteriormente.

En una base nueva también se cargan productos, sucursales, existencias y tres tickets ficticios para mostrar el historial. Estos tickets solo se crean cuando todavía no hay ventas registradas. Define las contraseñas locales de las cuentas `cajero`, `lider` y `encargado` en `.env`; comparte únicamente `.env.example` con valores de ejemplo.

## Acceso para el profesor

El profesor **no tiene que crear perfiles** si va a entrar a la misma instancia y base de datos donde ya están registradas las cuentas. Puede iniciar sesión con los usuarios existentes `cajero`, `lider` o `encargado` y la contraseña actual de cada cuenta. Comparte las contraseñas por un medio privado; no las agregues a este README ni al repositorio.

Si el profesor clona el repositorio y levanta su propia instancia, las cuentas de tu base local **no se copian desde Git**. En una base nueva, el backend crea las cuentas demo cuando `NETO_DEMO_USERS_ENABLED=true`, usando las claves definidas en el `.env` de esa instancia:

| Usuario | Perfil | Variable para definir la contraseña inicial |
|---|---|---|
| `cajero` | Cajero | `NETO_CAJERO_PASSWORD` |
| `lider` | Líder | `NETO_LIDER_PASSWORD` |
| `encargado` | Encargado | `NETO_ENCARGADO_PASSWORD` |

Después de configurar esas variables, ejecuta `docker compose up --build -d` y abre `http://localhost:5174` en la computadora que está ejecutando Docker. Si el nombre de usuario ya existe en esa base, el backend conserva la cuenta y su contraseña actual: cambiar `.env` no restablece contraseñas existentes. Las cuentas y contraseñas son distintas en cada base de datos.

GitHub contiene el código, no publica la aplicación ni da acceso remoto a tu base local. Si el profesor iniciará sesión desde otra computadora, necesita conectarse a una instancia que esté desplegada y accesible para él; la URL local `localhost` solo funciona en la computadora donde corre el sistema. Consulta [la guía de entrega con Docker](docs/ENTREGA_DOCKER.md) para preparar una instancia propia.

## Perfiles y confirmaciones

El sistema maneja los perfiles cajero, líder y encargado. Las acciones de administración dependen del perfil y se validan en el backend. Para las acciones que piden contraseña, el lector ZK puede verificar una huella local antes de pedirla; requiere iniciar el conector de Windows descrito en [fingerprint-bridge/LEEME.md](fingerprint-bridge/LEEME.md). La contraseña sigue validándose en el backend.

## Estructura del repositorio

```text
TIENDA_NETO_SISTEMA/
├── .env.example                 # Plantilla de configuración de Docker
├── README.md                    # Guía principal
├── compose.yaml                 # Servicios de base de datos, backend y frontend
├── fronted/                     # Aplicación React/Vite
│   └── src/                     # Componentes, servicios, modelos y estilos
├── servicioo/                   # API Java/Spring Boot
│   └── src/
│       ├── main/                # Código y recursos del backend
│       └── test/                # Prueba de contexto de Spring
├── tests/                       # Índice y casos de prueba documentados
├── data/database/               # Esquema SQL de referencia y notas de persistencia
├── assets/capturas/             # Capturas para documentación y exposición
└── docs/                        # Guías, avances y manuales
```

El código fuente permanece en las rutas convencionales de cada módulo (`fronted/src` y `servicioo/src`) para que npm, Vite, Maven y Spring Boot funcionen sin cambios de configuración.

## Documentación, pruebas y evidencias

- [Índice de documentos](docs/README.md)
- [Manual de usuario](docs/MANUAL_USUARIO.md)
- [Manual técnico](docs/MANUAL_TECNICO.md)
- [Diagramas del sistema](docs/DIAGRAMAS.md)
- [Inventario detallado de los archivos del repositorio](docs/INVENTARIO_REPOSITORIO.md)
- [Guía de Docker](docs/DOCKER.md)
- [Guía de entrega para el profesor con Docker](docs/ENTREGA_DOCKER.md)
- [Presentación actualizada del sistema de ventas](docs/PRESENTACION_SISTEMA_VENTAS_NETO_ACTUALIZADA.pptx)
- [Guía para exponer](docs/GUIA_EXPOSICION.md)
- [Avances para la presentación](docs/AVANCES_PROYECTO_PRESENTACION.md)
- [Casos de prueba y ubicación de pruebas](tests/README.md)
- [Datos y base de datos](data/database/README.md), incluido el [script SQL de creación del esquema](data/database/esquema_tienda_neto.sql)
- [Capturas](assets/capturas/README.md)

## Pruebas

Las pruebas automatizadas del backend y el estado de los casos funcionales se documentan en [tests/README.md](tests/README.md).

## Versión y licencia

Proyecto académico en desarrollo. 
