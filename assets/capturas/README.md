# Evidencias del sistema

Las copias adicionales se guardan en `publicadas/`. Antes de publicarlas se ocultaron nombres de cuenta, texto de contraseñas, identificadores locales y la imagen biométrica. No se incluye ninguna captura con una huella real legible.

## Docker

| Captura | Descripción |
|---|---|
| [docker-compose-ps](Docker/Captura%20de%20pantalla%202026-12-03%20103221.png) | Salida de `docker compose ps`: backend y frontend activos; base de datos saludable. |
| [Construcción de Compose](publicadas/construccion-docker-compose.png) | Primer comando desde una ruta sin Compose y construcción correcta desde la carpeta del proyecto. |
| [Servicios y configuración](publicadas/servicios-y-configuracion-docker.png) | Imágenes y contenedores creados; la captura muestra `.env.example`, sin contraseñas reales. |
| [Docker Desktop](publicadas/contenedores-en-docker-desktop.png) | Vista de los contenedores del proyecto en Docker Desktop. |

## Interfaz y operación

| Captura | Descripción |
|---|---|
| [Inicio de sesión](publicadas/inicio-de-sesion.png) | Pantalla inicial para acceder al sistema. |
| [Punto de venta](publicadas/punto-de-venta.png) | Formulario de venta y carrito; se ocultó el nombre de la cuenta. |
| [Historial](publicadas/historial-de-ventas.png) | Filtros y registros de ventas; se ocultó el nombre de la cuenta. |
| [Catálogo de productos](publicadas/catalogo-de-productos.png) | Formulario y tabla de productos; se ocultó el nombre de la cuenta. |
| [Sucursales y productos](publicadas/sucursales-y-productos.png) | Sección inferior del catálogo y listado de sucursales. |
| [Punto de venta con lector opcional](publicadas/captura-del-punto-de-venta.png) | Campos de venta, pago y código de barras. |
| [Sesión expirada](publicadas/inicio-de-sesion-expirada.png) | Mensaje de expiración de sesión; se ocultó el campo que tenía texto enmascarado. |

## Capturas recientes de la carpeta de trabajo

| Captura | Qué muestra |
|---|---|
| [Sesión expirada, 3 de diciembre de 2026](Pruebas%20del%20sistema/Captura%20de%20pantalla%202026-12-03%20112900.png) | Interfaz de acceso con el aviso de sesión vencida. Es evidencia visual del estado de la pantalla, no de una prueba funcional automatizada. |
| [Formulario de venta, 3 de diciembre de 2026](Pruebas%20del%20sistema/Captura%20de%20pantalla%202026-12-03%20112200.png) | Formulario de nueva venta sin productos agregados; no demuestra que una venta haya sido guardada. |

Estas capturas sirven para documentar la interfaz. Para completar los casos CP-01 a CP-06, registra una ejecución real, su resultado obtenido y una captura o reporte que muestre el resultado del caso.

## Conector ZK

| Captura | Descripción |
|---|---|
| [Conector iniciado](publicadas/conector-de-huella-iniciado.png) | Ejecución del script para iniciar el conector local. |
| [Permiso del conector](publicadas/permiso-del-conector-redactado.png) | Prueba del permiso local y del conector; se ocultó el identificador de Windows y datos de la consola. |
| [Demo ZK](publicadas/demo-zk-verificacion-redactada.png) | Pantalla del SDK con verificación exitosa; se ocultaron la huella y el número de serie del lector. |

Las pruebas biométricas publicadas sirven como evidencia de la aplicación del SDK; no contienen la imagen de una huella real.
