# Pruebas y casos de verificación

## Prueba automatizada existente

- Archivo: `../servicioo/src/test/java/com/tiendasneto/ventas/PruebasAplicacionVentasNetoTests.java`
- Alcance: comprueba que el contexto de Spring Boot pueda cargarse.
- Ejecución desde `servicioo/`: `mvnw.cmd test` en Windows o `./mvnw test` en otros sistemas.
- Resultado: pendiente de ejecución para esta organización del repositorio.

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
