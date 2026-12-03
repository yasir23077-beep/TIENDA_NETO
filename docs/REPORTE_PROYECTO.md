# Universidad del Istmo

## Sistema web de ventas e inventario para Tiendas NETO

**Carrera:** Licenciatura en Informática<br>
**Materia:** Tecnologías Web 2<br>
**Campus:** Ixtepec<br>
**Semestre y grupo:** Séptimo, 708<br>
**Docente:** Florentino Ruiz<br>
**Integrantes:** [Nombre completo — matrícula — usuario GitHub de cada integrante]<br>
**Fecha de entrega:** [Completar]<br>
**Versión:** Entrega académica — [parcial/final]

---

## Resumen

Este proyecto implementa un prototipo web de punto de venta para registrar ventas y consultar el inventario de varias sucursales. La solución separa la interfaz, la API y la persistencia en tres servicios: React con Vite, Java con Spring Boot y MariaDB. El sistema incluye catálogo de productos y sucursales, cuentas con roles, registro de ventas, movimientos de inventario e historial con auditoría. Docker Compose permite iniciar los servicios en un entorno local.

El alcance es académico y de demostración. El método de pago con tarjeta se registra como dato, pero no realiza cargos bancarios. El conector para lector ZKTeco es un componente local opcional para Windows; no forma parte de los contenedores.

## 1. Introducción

La operación de una tienda requiere registrar ventas, conocer existencias y controlar quién puede realizar cambios administrativos. Este proyecto reúne esas tareas en una aplicación web con persistencia centralizada por sucursal. La interfaz se comunica con una API que valida las solicitudes y aplica las reglas de negocio antes de guardar la información.

El sistema se desarrolló como prototipo escolar. Su propósito es demostrar una arquitectura de aplicación web y flujos básicos de venta e inventario; no sustituye una plataforma comercial de producción.

## 2. Planteamiento del problema

Cuando el registro de ventas y las existencias se manejan en procesos separados, consultar movimientos y mantener saldos por tienda se vuelve más difícil. Se propone una aplicación que relacione ventas, productos, sucursales y movimientos de inventario, y que mantenga un historial de operaciones relevantes.

## 3. Objetivos

### Objetivo general

Desarrollar un sistema web que centralice el registro de ventas y el control básico de inventario de varias sucursales.

### Objetivos específicos

- Registrar ventas de uno o varios productos y asociarlas con una sucursal.
- Guardar y consultar la forma de pago seleccionada.
- Administrar productos, precios y sucursales con permisos por perfil.
- Registrar entradas y salidas de inventario y consultar existencias por sucursal.
- Consultar ventas y conservar acciones relevantes en una bitácora.

## 4. Alcance y límites

El sistema implementa inicio de sesión, perfiles de cajero, líder y encargado, registro e historial de ventas, catálogos, inventario por sucursal, administración de usuarios y auditoría. Las operaciones sensibles pueden requerir confirmación de contraseña. El conector ZKTeco puede aportar una verificación biométrica local cuando está instalado y disponible.

La opción de tarjeta no procesa pagos. La impresión utiliza el diálogo del navegador y no controla directamente una impresora térmica. El prototipo no incluye alta disponibilidad ni operación sin conexión. El conector biométrico requiere Windows, el SDK compatible y configuración local.

## 5. Diseño e implementación

### Arquitectura

El navegador carga la aplicación React desde Nginx. Nginx reenvía las solicitudes `/api/` al backend Spring Boot. El backend aplica autenticación, autorización y reglas de negocio, y accede a MariaDB por medio de Spring Data JPA. Docker Compose coordina frontend, backend y base de datos; un volumen conserva la información entre reinicios.

### Tecnologías

| Componente | Tecnología documentada |
|---|---|
| Interfaz | React 19, Vite 8, Bootstrap 5 |
| API | Java 25, Spring Boot 4, Spring Security, Spring Data JPA |
| Persistencia | MariaDB 11.4; Hibernate crea o actualiza el esquema desde entidades JPA |
| Despliegue local | Docker Compose y Nginx |
| Conector opcional | C#/.NET Framework y SDK ActiveX ZKTeco en Windows |

Las versiones exactas de dependencias Java se administran en `servicioo/pom.xml`; las versiones de JavaScript quedan fijadas por `fronted/package-lock.json`.

### Modelo de datos

El modelo contiene las tablas `productos`, `sucursales`, `usuarios_sistema`, `ventas`, `existencias`, `movimientos_inventario` y `auditoria`. Las existencias se relacionan con producto y sucursal, con una restricción única por pareja. Las ventas se guardan por renglón y los productos que pertenecen a un mismo cobro pueden compartir un folio.

El esquema SQL de referencia está en [`data/database/esquema_tienda_neto.sql`](../data/database/esquema_tienda_neto.sql). El backend también mantiene el esquema con `spring.jpa.hibernate.ddl-auto=update`; el script SQL no se ejecuta automáticamente en Docker. Los datos de demostración se cargan desde el backend y las cuentas demo dependen de configuración.

### Seguridad y configuración

La configuración local se toma de `.env`, creado a partir de `.env.example`. El archivo real `.env` se excluye de Git. Spring Security controla el inicio de sesión y los permisos; las contraseñas se almacenan como hashes. La plantilla de entorno contiene marcadores, no claves de uso real.

## 6. Instalación y ejecución

Requisitos: Git, Docker Desktop con Docker Compose y conexión a Internet para obtener imágenes y dependencias en la primera ejecución.

Desde la raíz del repositorio:

```powershell
Copy-Item .\.env.example .\.env
```

Reemplaza los marcadores de `.env` por valores locales y luego ejecuta:

```powershell
docker compose up --build -d
docker compose ps
```

La interfaz se abre en `http://localhost:5174` de forma predeterminada. Los puertos se pueden cambiar en `.env`. Los pasos completos están en [`docs/ENTREGA_DOCKER.md`](ENTREGA_DOCKER.md) y [`docs/DOCKER.md`](DOCKER.md).

## 7. Pruebas y evidencias

El backend incluye una prueba de carga del contexto Spring y pruebas unitarias del servicio de confirmación de contraseña. El 3 de diciembre de 2026 se ejecutó `mvn.cmd test`: **4 pruebas aprobadas, 0 fallidas, 0 errores y 0 omitidas**. Estas pruebas cubren el arranque del contexto y la confirmación de contraseña; no sustituyen las pruebas funcionales de ventas, inventario y permisos. Esos casos están enumerados en [`tests/README.md`](../tests/README.md) y deben registrarse después de ejecutarlos manualmente.

Las capturas de Docker, pantallas del sistema y pruebas del conector se describen en [`assets/capturas/README.md`](../assets/capturas/README.md). El diagrama de arquitectura, casos de uso y modelo de datos se encuentra en [`docs/DIAGRAMAS.md`](DIAGRAMAS.md).

## 8. Conclusiones

El proyecto integra una interfaz web, una API con control de acceso y una base de datos relacional para representar los procesos básicos de venta e inventario en varias sucursales. La separación por servicios y la configuración con Docker Compose facilitan preparar el entorno de demostración en otra computadora.

El prototipo cubre los flujos descritos, pero su evaluación final debe considerar la ejecución de los casos funcionales en un entorno limpio, la revisión de las capturas y la configuración segura de las cuentas. Como trabajo posterior se pueden incorporar migraciones SQL versionadas, pruebas de integración de los flujos de negocio y una integración real con pagos si el alcance del curso lo requiere.

## Referencias

- Spring. (s. f.). *Spring Boot Reference Documentation*. https://docs.spring.io/spring-boot/
- Spring. (s. f.). *Spring Data JPA Reference Documentation*. https://docs.spring.io/spring-data/jpa/reference/
- Oracle. (s. f.). *Java Documentation*. https://docs.oracle.com/en/java/
- React. (s. f.). *React Documentation*. https://react.dev/learn
- Vite. (s. f.). *Vite Guide*. https://vite.dev/guide/
- MariaDB. (s. f.). *MariaDB Server Documentation*. https://mariadb.com/docs/server/
- Docker. (s. f.). *Docker Compose Documentation*. https://docs.docker.com/compose/

## Documentos del proyecto

- [README principal](../README.md)
- [Manual de usuario](MANUAL_USUARIO.md)
- [Manual técnico](MANUAL_TECNICO.md)
- [Diagramas](DIAGRAMAS.md)
- [Casos de prueba](../tests/README.md)

> **Antes de exportar a PDF:** completa todos los campos entre corchetes, confirma los nombres de integrantes y los datos del curso, y agrega cualquier requisito de formato que indique el docente. Este documento es un borrador editable basado en el estado actual del repositorio.
