# Datos y base de datos

El esquema relacional se administra con entidades JPA y `spring.jpa.hibernate.ddl-auto=update`. En Docker Compose, MariaDB almacena los datos en el volumen persistente `mariadb_data`.

## Script SQL

- [`esquema_tienda_neto.sql`](esquema_tienda_neto.sql) crea la base `tienda_neto` y las siete tablas actuales en MySQL/MariaDB. Se puede ejecutar desde una cuenta con permisos para crear bases de datos.
- El backend también crea o actualiza las tablas al iniciar. El script es una referencia y una alternativa para preparar la estructura; no está conectado como migración automática de Docker.
- El script no agrega filas de prueba. `CatalogoInicial` carga productos, sucursales, existencias y ventas de demostración al arrancar el backend; las cuentas de demostración se habilitan aparte con las variables de entorno documentadas en el README principal.

Los productos, sucursales y existencias de demostración se inicializan desde `servicioo/src/main/java/com/tiendasneto/ventas/configuracion/CatalogoInicial.java`. Los cambios de inventario se registran como movimientos. No se versionan aquí archivos binarios de base de datos, respaldos ni contraseñas; las claves locales se configuran en `.env`, que Git ignora.\n