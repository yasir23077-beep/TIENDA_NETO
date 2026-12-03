# Pruebas y casos de verificación

## Prueba automatizada existente

- Archivos: `../servicioo/src/test/java/com/tiendasneto/ventas/PruebasAplicacionVentasNetoTests.java` y `../servicioo/src/test/java/com/tiendasneto/ventas/servicio/ServicioConfirmacionContrasenaTests.java`.
- Alcance: comprueba que el contexto de Spring Boot pueda cargarse y que la confirmación de contraseña acepte claves válidas, conserve compatibilidad y rechace claves incorrectas o datos codificados inválidos.
- Ejecución desde `servicioo/`: `mvnw.cmd test` en Windows o `./mvnw test` en otros sistemas.
- Resultado del 3 de diciembre de 2026: **4 pruebas aprobadas, 0 fallidas, 0 errores y 0 omitidas** con `mvn.cmd test`. El wrapper `mvnw.cmd` falló antes de iniciar Maven por un error de PowerShell (`No se puede indizar en una matriz nula`); se ejecutó Maven directo con un directorio local de dependencias dentro del workspace.

## Casos funcionales propuestos

| ID | Caso | Resultado esperado | Resultado obtenido |
|---|---|---|---|
| CP-01 | Iniciar sesión con una cuenta activa | Se abre el sistema con el perfil correspondiente | Pendiente |
| CP-02 | Registrar una venta en efectivo | Se guarda `EFECTIVO` y se descuentan existencias | Pendiente |
| CP-03 | Registrar una venta con tarjeta | Se guarda `TARJETA` y se descuentan existencias | Pendiente |
| CP-04 | Registrar una venta con stock insuficiente | La API rechaza la operación y conserva el inventario | Pendiente |
| CP-05 | Registrar entrada de inventario con perfil autorizado | Aumenta el saldo y se conserva el movimiento | Pendiente |
| CP-06 | Intentar un cambio con perfil sin permiso | La API rechaza el cambio y no altera los datos | Pendiente |

Completa “Resultado obtenido” con evidencia de una ejecución real. No marques casos como aprobados sin probarlos.
