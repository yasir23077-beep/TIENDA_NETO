# Guía breve para exponer

Duración sugerida: 6 a 8 minutos. La presentación tiene 12 diapositivas.

## Antes de exponer

- Abre el sistema en <http://localhost:5174> y confirma que Docker Desktop está ejecutándose.
- En una instalación nueva hay productos, sucursales, existencias y tres tickets de ejemplo. Las cuentas se llaman `cajero`, `lider` y `encargado`; sus contraseñas se configuran en `.env`.
- Ten lista una demostración: iniciar sesión, buscar un artículo, agregarlo, revisar el total y mostrar el historial. El lector de código de barras y la impresora de tickets no forman parte de esta entrega; preséntalos como mejoras futuras.
- La huella es el único dispositivo usado. El Demo ZK reconoció el lector, pero el flujo completo del conector todavía requiere validación dentro del sistema.
- No muestres ni compartas `.env`, claves, datos personales ni plantillas de huella.

## Guion por diapositiva

1. **Portada:** “Presento un prototipo escolar de punto de venta. Es una propuesta académica independiente, no un sistema oficial ni un proyecto desplegado por Tiendas Neto.”
2. **Contexto:** “Elegimos Neto como caso de estudio porque comunica un modelo de tiendas cercanas y precios bajos, y tiene una operación distribuida. La información institucional se cita en la diapositiva.”
3. **Justificación:** “Además de ordenar ventas e inventario por tienda, tomamos en cuenta dos problemas reportados del sistema actual: caídas de servidor durante la semana y dificultad de uso. El prototipo propone un flujo más simple, pero no es un reemplazo validado.”
4. **Solución:** “El cajero selecciona sucursal, agrega productos, registra forma de pago y el sistema guarda ticket e impacto en existencias.”
5. **Funciones:** “Hay punto de venta, historial, inventario, catálogos, usuarios y bitácora. Los permisos se validan también en el backend.”
6. **Tecnología:** “React muestra la interfaz; Spring Boot aplica reglas y seguridad; MariaDB conserva la información. Docker Compose inicia los tres servicios.”
7. **Periféricos:** “Para esta entrega solo usamos el lector de huella ZK. El Demo del fabricante lo verificó; falta validar la integración de punta a punta. El lector de barras y la impresora de tickets quedan para una versión posterior.”
8. **Comparación:** “Según las observaciones compartidas, el sistema actual presenta caídas frecuentes y es difícil de usar. Nuestra propuesta busca simplificar la venta y mostrar inventario por tienda. No afirmamos que el prototipo resuelva la disponibilidad del servidor: no tiene redundancia ni modo sin conexión.”
9. **Ventajas y límites:** “El prototipo ayuda a demostrar venta e inventario por sucursal, pero no procesa tarjetas, no emite CFDI, no se integra a sistemas corporativos y requiere pruebas con usuarios y mejoras de disponibilidad.”
10. **Datos de demostración:** “Una base nueva carga datos ficticios para mostrar el flujo y el historial. Los tickets de ejemplo solo aparecen si aún no hay ventas.”
11. **Cierre:** “El aprendizaje principal fue unir el registro de caja con inventario y consulta histórica. La siguiente etapa sería validar procesos, seguridad e integraciones.”
12. **Fuentes:** “Usamos el sitio público de Tiendas Neto solo para el contexto de la empresa. El resto describe nuestro código y sus límites.”

## Respuestas cortas a posibles preguntas

**¿Es el sistema que usa Neto?** No. Es un prototipo escolar independiente inspirado en un escenario de tiendas con varias sucursales.

**¿Qué diferencia hay con el punto de venta de los empleados?** Según las observaciones compartidas, el sistema actual presenta caídas frecuentes y una interfaz difícil de usar. Nuestro prototipo propone un flujo más claro, pero no demuestra alta disponibilidad ni está validado con empleados.

**¿La opción tarjeta cobra al banco?** No. Solo registra el método seleccionado; no procesa pagos.

**¿Qué datos incluye una base nueva?** Productos, sucursales, stock demo, cuentas demo configurables y tres tickets ficticios.

**¿Cómo se entrega Docker?** Se comparte el enlace a la rama `feature/diseno-sistema`. El profesor clona esa rama, configura su propio `.env` y ejecuta `docker compose up --build -d`, siguiendo `ENTREGA_DOCKER.md`.

**¿Qué dispositivos se usaron?** Solo el lector de huella ZK; se comprobó en el Demo del fabricante. Código de barras e impresora se proponen para una versión posterior.

**¿La huella ya está integrada al flujo de ventas?** El lector fue probado con el Demo. El conector del proyecto está preparado, pero la verificación de extremo a extremo dentro del sistema todavía debe comprobarse.
