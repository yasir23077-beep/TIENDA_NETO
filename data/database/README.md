# Datos y base de datos

El esquema relacional se administra con entidades JPA y `spring.jpa.hibernate.ddl-auto=update`. En Docker Compose, MariaDB almacena los datos en el volumen persistente `mariadb_data`.

Los productos, sucursales y existencias de demostración se inicializan desde `servicioo/src/main/java/com/tiendasneto/ventas/configuracion/CatalogoInicial.java`. Los cambios de inventario se registran como movimientos. No se versionan aquí archivos binarios de base de datos, respaldos ni contraseñas; las claves locales se configuran en `.env`, que Git ignora.

No hay scripts SQL de creación versionados actualmente; el esquema lo construye Hibernate a partir de las entidades del backend.
