# Manual técnico

## 1. Alcance y componentes

Sistema web de punto de venta para desarrollo y demostración académica. El repositorio contiene tres servicios Docker:

| Servicio | Tecnología | Responsabilidad | Puerto local predeterminado |
|---|---|---|---|
| `frontend` | React, Vite y Nginx | Interfaz, recursos estáticos y proxy `/api/` hacia backend | 5174 |
| `backend` | Java 25, Spring Boot, Spring Security, JPA | API REST, reglas de negocio, autenticación y acceso a datos | 8081 (contenedor 8080) |
| `database` | MariaDB 11.4 | Persistencia del sistema | 3307 (contenedor 3306) |

El diseño de red, servicios, variables y volumen se define en `compose.yaml`. La construcción del backend y frontend es multi-etapa. MariaDB usa el volumen nombrado `mariadb_data`.

## 2. Estructura del repositorio

```text
compose.yaml                 Orquestación de los servicios
.env.example                 Plantilla de configuración local
.dockerignore                Exclusiones del contexto Docker
fronted/                     Aplicación React y configuración Nginx
  Dockerfile                 Build Vite y etapa Nginx
  nginx.conf                 SPA y proxy /api/
  src/                       Vistas, componentes, modelos y servicios HTTP
servicioo/                   API Spring Boot
  Dockerfile                 Build Maven y runtime Java
  pom.xml                    Dependencias y configuración Maven
  src/main/java/...          Controladores, servicios, entidades y seguridad
  src/main/resources/         Configuración Spring
  src/test/                  Pruebas automatizadas existentes
fingerprint-bridge/          Conector ZK de Windows, separado de Docker
data/database/               Esquema SQL de referencia y notas de persistencia
docs/                        Manuales, diagramas y guías
```

## 3. Preparar e iniciar

Requiere Git, Docker Desktop con contenedores Linux y conexión a Internet la primera vez. Desde la raíz:

```powershell
Copy-Item .\.env.example .\.env
notepad .\.env
docker compose up --build -d
docker compose ps
```

Reemplaza los marcadores por claves locales propias antes de arrancar. No publiques `.env`. Frontend: `http://localhost:5174`. Consulta instrucciones ampliadas en [DOCKER.md](DOCKER.md) y [ENTREGA_DOCKER.md](ENTREGA_DOCKER.md).

Comandos administrativos:

```powershell
docker compose logs -f backend
docker compose logs -f frontend
docker compose down
```

`down` conserva el volumen; `down -v` lo elimina. No uses `-v` si necesitas conservar la base local.

## 4. Configuración

Compose consume las variables desde `.env`:

| Variable | Propósito |
|---|---|
| `MARIADB_DATABASE`, `MARIADB_USER` | Base y cuenta de aplicación |
| `MARIADB_PASSWORD`, `MARIADB_ROOT_PASSWORD` | Claves para base y administración |
| `MARIADB_PORT`, `BACKEND_PORT`, `FRONTEND_PORT` | Puertos publicados en el host |
| `NETO_DEMO_USERS_ENABLED` | Habilita cuentas de demostración en una configuración nueva |
| `NETO_CAJERO_PASSWORD`, `NETO_LIDER_PASSWORD`, `NETO_ENCARGADO_PASSWORD` | Claves iniciales de las cuentas demo |

La API también admite `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` y `FRONTEND_ORIGIN` para ejecución directa fuera de Compose. Las cuentas iniciales solo se crean según la configuración y las reglas de inicialización; cambiar `.env` no cambia la contraseña de usuarios ya existentes.

## 5. Comunicación y datos

El navegador carga Nginx. Nginx sirve el frontend y reenvía `/api/` a `backend:8080`. Spring Boot se conecta a MariaDB por `database:3306`; esos nombres funcionan dentro de la red Compose. Desde programas del host, MariaDB se alcanza por `localhost:3307` si ese puerto está publicado.

JPA crea o actualiza el esquema conforme a las entidades usando `spring.jpa.hibernate.ddl-auto=update`. No es un sistema de migraciones versionadas. `CatalogoInicial` carga datos de demostración cuando corresponde. Para migraciones o datos de producción, realiza respaldos y prepara cambios de esquema controlados.

Entidades principales y límites de relaciones se describen en [DIAGRAMAS.md](DIAGRAMAS.md). `Existencia` y `MovimientoInventario` mantienen relaciones JPA con producto y sucursal. `Venta` guarda `productoId` y el nombre de sucursal como campos escalares, así que el modelo actual no es una cabecera normalizada de ticket con una tabla de detalles.

## 6. API y seguridad

La mayoría de rutas operativas usa sesión web y protección CSRF. Los controladores están en `servicioo/src/main/java/com/tiendasneto/ventas/controlador/`.

| Prefijo | Uso |
|---|---|
| `/api/auth` | CSRF, inicio/cierre de sesión y consulta de sesión |
| `/api/ventas` | Consulta, registro individual o lote, actualización, devolución y cancelación |
| `/api/productos` | Consulta y administración de productos |
| `/api/sucursales` | Consulta y administración de sucursales |
| `/api/inventario` | Consulta de existencias y registro de movimientos |
| `/api/usuarios` | Consulta y administración de cuentas con autorización |
| `/api/auditoria` | Consulta de bitácora, restringida al encargado |

Los permisos se aplican con Spring Security y validaciones por rol en los controladores. Las contraseñas se almacenan como hash; las acciones sensibles pueden requerir confirmación de contraseña. La huella es validada por un programa local independiente y no por la API.

## 7. Conector biométrico

`fingerprint-bridge/` es una aplicación Windows de 32 bits basada en ActiveX ZKFinger. No se monta en Docker. Ejecuta localmente el puerto `127.0.0.1:8765`, limita orígenes y guarda la plantilla protegida con DPAPI para el usuario de Windows. El archivo local es `%LOCALAPPDATA%\NetoVentas\fingerprint.dat`. El conector actual guarda una plantilla, no una lista de dedos. Revisa [fingerprint-bridge/LEEME.md](../fingerprint-bridge/LEEME.md) para SDK, compilación y permisos.

## 8. Operación y diagnóstico

| Problema | Revisión inicial |
|---|---|
| `database` no queda `healthy` | `docker compose logs database`; revisa claves del `.env` y estado del volumen. |
| Backend reinicia o no conecta | `docker compose logs backend`; dentro de Compose la URL SQL debe usar host `database`, no `localhost`. |
| Frontend muestra error de API | `docker compose logs frontend backend`; comprueba proxy Nginx y que ambos servicios estén arriba. |
| Puerto ocupado | Cambia el puerto de host correspondiente en `.env` y vuelve a crear los servicios. |
| Build usa dependencias viejas | Reconstruye con `docker compose up --build -d`. |
| No se inicia lector ZK | Cierra el Demo ZK u otra app que utilice el sensor; verifica SDK/ActiveX y ejecuta el conector en Windows. |

## 9. Seguridad, datos y límites

- `.env` contiene secretos locales: no se sube a Git ni se distribuye. Usa `.env.example` como plantilla.
- Los datos del volumen son locales a la máquina; Git no contiene una copia automática de la base.
- Las cuentas demo son para desarrollo/exposición; desactívalas en un despliegue real.
- La forma de pago tarjeta es un dato registrado, no una integración bancaria.
- La impresión abre el diálogo del navegador; no es impresión térmica directa ni configura corte/cajón.
- El lector físico de barras requiere verificar que se comporte como teclado y que sus códigos existan en catálogo.
- La huella requiere Windows y SDK ZK compatible; la plantilla queda ligada a la cuenta de Windows que la registró.
- La configuración documentada está orientada a uso académico local, no a producción.

