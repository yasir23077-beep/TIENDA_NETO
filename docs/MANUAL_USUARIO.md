# Manual de usuario

## 1. Propósito

Este manual explica el uso del sistema web NETO para registrar ventas, revisar el historial, consultar el resumen de sucursales y administrar productos, existencias y cuentas según el perfil de acceso.

## 2. Requisitos y acceso

El sistema debe estar iniciado con Docker Compose. En el navegador abre `http://localhost:5174`. Para entrar usa el nombre de usuario y la contraseña que entregó quien configuró el entorno. Las cuentas demo disponibles dependen de las variables `NETO_*_PASSWORD` configuradas en `.env`; no hay una contraseña universal.

Si aparece un error de conexión, confirma que Docker Desktop esté abierto y ejecuta `docker compose ps` desde la carpeta del proyecto. La base debe aparecer como `healthy` y frontend/backend como activos.

## 3. Perfiles

Los permisos se aplican también en el backend; ocultar una opción en la pantalla no sustituye esa validación.

| Perfil | Acceso principal |
|---|---|
| Cajero | Registrar ventas, consultar historial/resumen y consultar catálogos. Puede consultar cuentas y, con autorización mediante la contraseña de un encargado activo, editar o desactivar otras cuentas sin cambiar su rol. No puede crear cuentas ni acceder a auditoría. |
| Líder de tienda | Registrar ventas, consultar información, administrar productos/sucursales e inventario, y realizar acciones autorizadas sobre ventas. |
| Encargado de tienda | Funciones de líder, administración de usuarios y acceso a la bitácora de auditoría. |

Las acciones restringidas pueden solicitar contraseña. Si está instalado y abierto el conector ZK local, el flujo también puede pedir una lectura de huella; la contraseña sigue siendo validada por el servidor.

## 4. Registrar una venta

1. Entra con una cuenta activa y abre **Punto de venta** o **Nueva venta**.
2. Selecciona la sucursal correspondiente.
3. Busca un producto por código, nombre o categoría, o escribe/escanea su código en el campo **Código de barras** y confirma con Enter. El código debe coincidir con uno del catálogo. La operación con el lector físico depende de que el dispositivo escriba como teclado; comprueba ese comportamiento antes de usarlo en caja.
4. Indica la cantidad y agrega cada artículo al carrito. Verifica que las existencias alcancen para la venta.
5. Elige **Efectivo** o **Tarjeta**. La opción Tarjeta solo registra el método seleccionado; no procesa ni autoriza pagos bancarios.
6. Revisa el carrito y el total, y pulsa **Cobrar y registrar venta**.
7. El sistema guarda el movimiento y actualiza las existencias de la sucursal. Al completar el cobro se prepara un ticket en pantalla.

## 5. Imprimir el último ticket

Después de registrar una venta, pulsa **Imprimir último ticket**. Se abre el diálogo de impresión del navegador. Elige la impresora instalada en Windows y revisa tamaño de papel, orientación y escala antes de imprimir. Si aparece **Adobe PDF**, es el destino seleccionado actualmente; cámbialo por la impresora física.

La impresión actual usa `window.print()` del navegador. No envía comandos ESC/POS ni controla directamente el corte de papel o el cajón de dinero. La impresora térmica debe estar instalada y configurada en Windows.

## 6. Historial, resumen y exportación

- En **Tickets cobrados / Historial**, busca por folio, producto, cantidad o sucursal; filtra por sucursal y fechas, y cambia de página.
- **Exportar CSV** descarga las filas que cumplen los filtros.
- En **Resumen**, consulta transacciones y venta acumulada por sucursal; puedes buscar y exportar los resultados.
- Líderes y encargados pueden editar, devolver o cancelar tickets conforme a las reglas mostradas. Confirma los datos antes de aplicar una acción: algunas modifican inventario y requieren contraseña.

## 7. Catálogo e inventario

- **Catálogos:** permite buscar productos y sucursales. Líderes y encargados pueden crear o editar productos y agregar sucursales; las acciones disponibles dependen del rol y las validaciones del servidor.
- **Inventario:** elige una sucursal y registra el movimiento con producto, tipo, cantidad y motivo. Los movimientos sensibles requieren confirmación. Revisa la existencia resultante antes de guardar.

## 8. Administración de usuarios y auditoría

- En **Usuarios**, busca por nombre, cuenta, rol o estado. El formulario permite crear cuentas cuando el perfil lo autoriza y editar los datos permitidos. Una contraseña nueva debe cumplir la longitud indicada en pantalla; al editar, dejarla vacía conserva la existente.
- La opción **Auditoría** está disponible para el encargado. Muestra acciones registradas con fecha, usuario, rol, tipo de operación y entidad.
- Para salir, usa **Cerrar sesión**. Si vence la sesión, vuelve a iniciar sesión.

## 9. Lector de huella ZK

La huella es un complemento local de Windows, independiente de Docker. Consulta [la guía del conector](../fingerprint-bridge/LEEME.md). El conector actual conserva una sola plantilla por usuario de Windows; registrar otro dedo reemplaza la plantilla anterior. No registres otro dedo si necesitas conservar la huella actual. La biometría ayuda en la confirmación, pero no reemplaza la contraseña del servidor.

El lector de barras físico y la impresora deben probarse en la computadora destino. El lector de barras puede comportarse como teclado; la impresión abre el diálogo del navegador y requiere escoger el dispositivo correcto.

## 10. Datos de demostración

En una base nueva, la inicialización puede cargar productos, sucursales, existencias y tickets ficticios. No son datos reales. Los cambios permanecen en el volumen de MariaDB de esa computadora. `docker compose down` conserva los datos; `docker compose down -v` los elimina.

## 11. Problemas comunes

| Síntoma | Qué revisar |
|---|---|
| No abre la página | Comprueba Docker y el puerto frontend en `.env`; luego revisa `docker compose ps`. |
| No permite iniciar sesión | Confirma usuario, contraseña configurada y que la cuenta esté activa. Mira los registros del backend si continúa. |
| No encuentra el producto | Revisa que el código, nombre o categoría estén en el catálogo y que el producto esté disponible. |
| El lector no agrega productos | Escribe el código en el campo y pulsa Enter; verifica que el lector USB funcione como teclado y envíe Enter. |
| No imprime | Registra primero una venta; en el diálogo selecciona la impresora física y revisa el papel configurado en Windows. |
| No funciona la huella | Abre el conector local, cierra el Demo ZK si está usando el sensor y revisa su guía. |
| Falló una operación protegida | Confirma la contraseña de la sesión y revisa que el rol pueda realizar esa acción. |

