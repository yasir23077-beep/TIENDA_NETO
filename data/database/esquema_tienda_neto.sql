-- Esquema inicial para MySQL/MariaDB basado en las entidades JPA del backend.
-- El backend tambien crea o actualiza estas tablas al iniciar (ddl-auto=update).
-- Este archivo crea solo la estructura; los datos demo se cargan desde CatalogoInicial.

CREATE DATABASE IF NOT EXISTS tienda_neto
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE tienda_neto;

CREATE TABLE IF NOT EXISTS productos (
  id BIGINT NOT NULL AUTO_INCREMENT,
  codigo VARCHAR(40) NOT NULL,
  nombre VARCHAR(160) NOT NULL,
  categoria VARCHAR(80),
  precio DECIMAL(10,2) NOT NULL,
  activo BIT(1) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_productos_codigo (codigo),
  UNIQUE KEY uk_productos_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS sucursales (
  id BIGINT NOT NULL AUTO_INCREMENT,
  codigo VARCHAR(30) NOT NULL,
  nombre VARCHAR(140) NOT NULL,
  activa BIT(1) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_sucursales_codigo (codigo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS usuarios_sistema (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(60) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  nombre VARCHAR(120) NOT NULL,
  rol VARCHAR(20) NOT NULL,
  activo BIT(1) NOT NULL,
  sucursal_id BIGINT,
  sucursal_configurada BIT(1),
  PRIMARY KEY (id),
  UNIQUE KEY uk_usuarios_sistema_username (username),
  CONSTRAINT fk_usuarios_sistema_sucursal FOREIGN KEY (sucursal_id) REFERENCES sucursales (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ventas (
  id BIGINT NOT NULL AUTO_INCREMENT,
  folio VARCHAR(32),
  producto_id BIGINT,
  inventario_aplicado BIT(1) NOT NULL,
  cantidad_devuelta INT NOT NULL,
  estado VARCHAR(20) NOT NULL,
  motivo_estado VARCHAR(240),
  fecha_estado DATETIME(6),
  producto VARCHAR(255) NOT NULL,
  cantidad INT NOT NULL,
  precio_unitario DECIMAL(10,2) NOT NULL,
  total DECIMAL(10,2) NOT NULL,
  fecha DATETIME(6) NOT NULL,
  sucursal VARCHAR(140),
  forma_pago VARCHAR(20) NOT NULL DEFAULT 'EFECTIVO',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS existencias (
  id BIGINT NOT NULL AUTO_INCREMENT,
  producto_id BIGINT NOT NULL,
  sucursal_id BIGINT NOT NULL,
  cantidad INT NOT NULL,
  version BIGINT NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_existencias_producto_sucursal (producto_id, sucursal_id),
  CONSTRAINT fk_existencias_producto FOREIGN KEY (producto_id) REFERENCES productos (id),
  CONSTRAINT fk_existencias_sucursal FOREIGN KEY (sucursal_id) REFERENCES sucursales (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS movimientos_inventario (
  id BIGINT NOT NULL AUTO_INCREMENT,
  producto_id BIGINT NOT NULL,
  sucursal_id BIGINT NOT NULL,
  tipo VARCHAR(20) NOT NULL,
  cantidad INT NOT NULL,
  existencia_resultante INT NOT NULL,
  usuario VARCHAR(120) NOT NULL,
  motivo VARCHAR(240),
  fecha DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_movimientos_producto FOREIGN KEY (producto_id) REFERENCES productos (id),
  CONSTRAINT fk_movimientos_sucursal FOREIGN KEY (sucursal_id) REFERENCES sucursales (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS auditoria (
  id BIGINT NOT NULL AUTO_INCREMENT,
  fecha DATETIME(6) NOT NULL,
  usuario VARCHAR(120) NOT NULL,
  rol VARCHAR(40) NOT NULL,
  accion VARCHAR(40) NOT NULL,
  entidad VARCHAR(60) NOT NULL,
  entidad_id BIGINT,
  detalle VARCHAR(500),
  sucursal VARCHAR(140),
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
