# Sistema de ventas NETO

Proyecto académico de punto de venta con frontend React + Vite y backend Spring Boot + MySQL.

## Estado de acceso

- Repositorio: código fuente y documentación.
- Aplicación desplegada: pendiente. GitHub almacena el código, pero no ejecuta por sí mismo Spring Boot ni MySQL.
- URL pública del frontend: agregar después del despliegue.
- URL pública del backend: agregar después del despliegue.

Las rutas de API de abajo se combinan con la URL base del backend. En desarrollo local, la API escucha en `http://localhost:8080`; Vite sirve el frontend en `http://localhost:5173` y reenvía `/api` al backend.

## Tecnologías

- Java 25, Spring Boot, Spring Security, Spring Data JPA y Bean Validation.
- React, Vite y Bootstrap.
- MySQL.

## Ejecutar localmente en Windows

1. Inicia MySQL y crea/usa la base `tienda_neto`.
2. En PowerShell, configura las credenciales de la base de datos y, si necesitas crear cuentas demo nuevas, claves de demostración propias. No uses ni publiques contraseñas reales:

   ```powershell
   $env:DB_URL = 'jdbc:mysql://localhost:3306/tienda_neto?createDatabaseIfNotExist=true'
   $env:DB_USERNAME = 'root'
   $env:DB_PASSWORD = ''
   $env:FRONTEND_ORIGIN = 'http://localhost:5173'
   $env:NETO_DEMO_USERS_ENABLED = 'true'
   $env:NETO_CAJERO_PASSWORD = Read-Host 'Clave demo para cajero'
   $env:NETO_LIDER_PASSWORD = Read-Host 'Clave demo para lider'
   $env:NETO_ENCARGADO_PASSWORD = Read-Host 'Clave demo para encargado'
   .\mvnw.cmd spring-boot:run
   ```

   Las cuentas demo se crean solo si sus nombres de usuario todavía no existen. Las variables de entorno son la configuración efectiva; `.env.example` es solo una plantilla y Spring Boot no la carga automáticamente.

3. En otra terminal, inicia el frontend:

   ```powershell
   cd fronted
   npm ci
   npm run dev -- --port 5173 --strictPort
   ```

4. Abre `http://localhost:5173`.

## Endpoints REST

La API requiere sesión salvo las rutas de autenticación indicadas. El inicio de sesión y las operaciones que modifican datos usan protección CSRF. Los roles se verifican en el backend.

| Método | Ruta | Acceso / resultado |
|---|---|---|
| GET | `/api/auth/csrf` | Público; entrega el token CSRF. |
| POST | `/api/auth/login` | Inicia sesión con JSON. |
| GET | `/api/auth/me` | Usuario autenticado; consulta la sesión actual. |
| POST | `/api/auth/logout` | Usuario autenticado; cierra sesión. |
| GET | `/api/productos` | Lista de productos activos; HTTP 200. |
| GET | `/api/productos/{id}` | Producto por ID; HTTP 200 o 404. |
| POST | `/api/productos` | Líder/encargado; recibe JSON, valida y responde 201 con `Location` o 400 con errores. |
| PUT | `/api/productos/{id}` | Líder/encargado; actualiza un producto. |
| GET | `/api/sucursales` | Consulta sucursales. |
| POST | `/api/sucursales` | Líder/encargado; registra una sucursal. |
| GET | `/api/ventas` | Consulta historial de ventas. |
| GET | `/api/ventas/{id}` | Consulta una venta. |
| POST | `/api/ventas` | Registra una venta. |
| POST | `/api/ventas/lote` | Registra varias líneas de una venta. |
| POST | `/api/ventas/{id}/devoluciones` | Líder/encargado; devuelve una cantidad parcial o completa, requiere motivo y reintegra inventario. |
| POST | `/api/ventas/{id}/cancelacion` | Líder/encargado; cancela todo el ticket del folio, requiere motivo y conserva el historial. |
| PUT | `/api/ventas/{id}` | Líder/encargado; actualiza una venta. |
| DELETE | `/api/ventas/{id}` | Compatibilidad; registra una cancelación lógica y conserva la venta. |
| GET | `/api/inventario?sucursalId={id}` | Consulta existencias de productos en una sucursal; los productos sin movimientos inician en cero. |
| POST | `/api/inventario/movimientos` | Líder/encargado; registra entradas o salidas de existencias y motivo opcional. |
| GET, POST | `/api/usuarios` | Solo encargado; consulta y crea usuarios. |
| PUT | `/api/usuarios/{id}` | Solo encargado; actualiza usuarios. |
| GET | `/api/auditoria` | Solo encargado; consulta la bitácora. |

El inventario se controla por sucursal. Registra una entrada para cargar el stock inicial de cada producto y tienda. Las ventas descuentan existencias automáticamente; el sistema rechaza ventas que exceden el stock disponible.

Para el profesor, cuando se despliegue la aplicación, agrega aquí la URL del frontend y la base pública de la API. No publiques contraseñas, tokens, archivos de base de datos ni archivos `.env` en el repositorio.
