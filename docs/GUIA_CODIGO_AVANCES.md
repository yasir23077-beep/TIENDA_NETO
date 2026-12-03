# Guía comentada de los archivos de avances

Esta guía explica los diez archivos que se abrieron en el editor para revisar la huella simulada, el diseño y las formas de pago. Los comentarios se añadieron en el código donde aclaran una sección; los archivos Java ya contienen comentarios. Las líneas de CSS agrupan varias propiedades en una sola línea, así que se explica cada regla por selector.

## 1. `fronted/src/presentacion/componentes/ConfirmacionAccion.jsx`

Muestra el diálogo de confirmación para acciones delicadas y la simulación visual de huella.

- `import`: obtiene `useState` para guardar contraseña/estado simulado y `useEffect` para reiniciarlos.
- `ConfirmacionAccion({ solicitud, onResolver })`: recibe la acción pendiente y una función para devolver la decisión.
- Los dos `useState`: conservan la contraseña escrita y si se pulsó el botón de huella simulada.
- `useEffect`: vacía ambos estados cuando cambia la solicitud, evitando datos de una acción anterior.
- `if (!solicitud) return null`: no muestra el cuadro si no hay una acción que confirmar.
- `confirmar`: detiene el envío HTML; bloquea el avance si falta la simulación requerida y devuelve la contraseña (o `true`) a quien abrió el diálogo.
- El `return` dibuja la capa y el diálogo accesible. `solicitud.titulo`, `solicitud.texto` y `solicitud.boton` personalizan su contenido.
- El bloque `simulacion-huella` solo representa una huella mediante SVG y cambia el mensaje al pulsar “Simular huella”. No captura ni compara huellas reales.
- El `input type="password"` oculta lo escrito y queda deshabilitado hasta terminar la simulación cuando esta es obligatoria.
- “Cancelar” llama a `onResolver(null)`. “Confirmar” se deshabilita hasta cumplir los requisitos.

## 2. `fronted/src/estilos/estilosBase.css`

Contiene estilos compartidos por la aplicación. No cambia datos ni permisos.

- `.simulacion-huella` (aprox. línea 110): ordena el aviso como fila, agrega espacio, borde, fondo y separación interior.
- `.simulacion-huella-icono` y su regla `svg` (líneas siguientes): centran y dimensionan el dibujo de huella.
- Las reglas `strong`, `p` y `.btn` ajustan título, explicación y botón del aviso.
- El `@media (max-width: 480px)` permite que el bloque se acomode en pantallas angostas.
- `.payment-method-picker` (aprox. línea 672): crea dos columnas para las opciones de pago.
- `.payment-method-option`: alinea icono y texto y define tamaño, borde, color y transición.
- `.payment-method-option input`: oculta visualmente el radio nativo sin quitar su función de selección.
- `.selected`, `:focus-within` y `:hover`: muestran selección, foco de teclado y respuesta al puntero.
- El `@media (max-width: 430px)` apila las opciones en una sola columna.

## 3. `fronted/src/presentacion/Aplicacion.jsx`

Es el componente principal: conecta pantallas, servicios, sesión, permisos y acciones.

- Los `import` cargan componentes de interfaz y funciones para consultar/modificar datos.
- `moneda` configura el formato de importes en pesos mexicanos.
- `Aplicacion()` declara estados de usuario, ventas, productos, sucursales, carga, errores y pestaña activa.
- `resolverConfirmacionRef` conserva la función que espera la respuesta del diálogo.
- `pedirConfirmacion`: crea una promesa, guarda cómo resolverla y abre la confirmación. Si la acción pide contraseña, también activa el paso visual simulado.
- `resolverConfirmacion`: cierra el diálogo y entrega el resultado a la promesa pendiente.
- Los `useEffect` recuperan la sesión y cargan datos, catálogos, existencias o auditoría según la pestaña y el perfil.
- Los manejadores de venta llaman a los servicios de API y actualizan los mensajes/listas tras cada respuesta.
- `exportarVentas` forma las columnas del CSV e incluye “Forma de pago” junto con los importes y el estado.
- El JSX final organiza la navegación y dibuja la pantalla seleccionada. Las condiciones por perfil ocultan acciones que el usuario no puede ejecutar.

## 4. `fronted/src/presentacion/componentes/FormularioVenta.jsx`

Captura una venta o un carrito de varios productos, valida cantidades frente a existencias y permite editar una venta.

- Los imports de React manejan estado y efectos; `calcularTotalVenta` y `normalizarVenta` vienen del modelo.
- `moneda` presenta importes como MXN.
- `FormularioVenta(...)` recibe catálogos, sucursal, venta a editar y funciones de guardar/cancelar.
- Los estados (`productoId`, `cantidad`, `sucursal`, `formaPago`, `carrito`, `guardando`, errores y código) representan los campos del formulario y su proceso.
- `productoSeleccionado` y `stockSeleccionado` buscan el artículo y su inventario de la sucursal.
- `productosFiltrados` limita el catálogo por código, nombre o categoría.
- `totalCarrito` suma precio por cantidad. `totalEdicion` calcula el importe de una edición.
- El primer `useEffect` rellena el formulario con la venta que se va a editar, incluida su forma de pago. El segundo selecciona una sucursal inicial.
- `seleccionarProductoPorCodigo` busca el código digitado/escaneado, muestra error si no existe y selecciona el artículo si lo encuentra.
- `agregarAlCarrito` comprueba producto, cantidad entera y existencias; después agrega el producto o acumula sus unidades.
- `manejarEnvio` valida sucursal. En edición normaliza una venta individual; en una compra nueva envía sucursal, `formaPago` y productos del carrito.
- En el JSX, los radio buttons asignan `EFECTIVO` o `TARJETA`. El aviso indica que solo se registra el método, no información bancaria.
- La tabla del carrito presenta producto, precio, cantidad e importe; el botón de envío cobra/guarda y los otros controles permiten quitar o vaciar artículos.

## 5. `fronted/src/modelos/venta.js`

Centraliza conversiones y cálculo que usa el formulario.

- `normalizarVenta`: recibe producto, cantidad, precio, sucursal y método de pago.
- `producto.trim()`: quita espacios al inicio/final; `Number(...)` convierte cantidad y precio de texto a números.
- `sucursal` y `formaPago`: se copian al objeto que se envía al servicio.
- `calcularTotalVenta`: multiplica cantidad por precio y entrega dos decimales para mostrar el importe.

## 6. `fronted/src/presentacion/componentes/TablaVentas.jsx`

Muestra el historial de ventas, su pago y las acciones habilitadas para el perfil.

- `moneda`: formatea importes MXN.
- `TablaVentas(...)`: recibe ventas, estado de carga, permisos y callbacks para acciones.
- `mostrarAcciones`: decide si se dibuja la columna de acciones.
- El encabezado define las columnas del historial, incluida “Pago”.
- Las filas convierten fecha e importes para mostrarlos y presentan `Tarjeta` cuando `formaPago` es `TARJETA`; en otro caso presentan `Efectivo`.
- Las condiciones alrededor de Editar, Devolver y Cancelar ticket ocultan acciones no permitidas o incompatibles con el estado.
- Las filas finales presentan indicador de carga o mensaje cuando la búsqueda no devuelve ventas.

## 7. `servicioo/src/main/java/com/tiendasneto/ventas/modelo/Venta.java`

Es la entidad que representa una fila de venta en la base de datos.

- `package` e `import`: ubican la clase y cargan anotaciones JPA, importes y fecha.
- `@Entity` y `@Table(name = "ventas")`: indican que JPA persiste la clase en la tabla `ventas`.
- Los campos y sus anotaciones guardan identificador, folio, producto, cantidades, precio, total, fecha, sucursal y estado.
- `formaPago`: agrega la columna de pago, limita su longitud y usa `EFECTIVO` como valor predeterminado.
- El constructor vacío permite que JPA reconstruya la entidad.
- `asignarFecha` llena la fecha antes de insertar si todavía está vacía.
- Getters y setters permiten leer/escribir propiedades desde el backend y serializarlas.

## 8. `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/solicitud/SolicitudVentaMultiple.java`

Define y valida los datos que recibe la API para una venta con varios productos.

- Los `import` habilitan validaciones y listas.
- El record `SolicitudVentaMultiple` contiene sucursal, lista de productos y forma de pago.
- `@NotBlank`, `@Size`, `@NotEmpty` y `@Valid` verifican campos obligatorios, límites y detalles de cada artículo.
- `@Pattern(regexp = "EFECTIVO|TARJETA")` acepta solo los dos valores de método previstos.
- El record anidado `Detalle` contiene `productoId` y `cantidad`; las anotaciones exigen valores positivos.
- Java genera constructor y métodos de acceso del record.

## 9. `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/respuesta/RespuestaVenta.java`

Define los datos que el backend devuelve al frontend para cada venta.

- Los `import` cargan la entidad, tipo decimal y fecha.
- Los campos del record describen venta, estado, devolución, total neto y forma de pago.
- `desde(Venta venta)` convierte la entidad a respuesta.
- `devuelta` lee unidades devueltas; `neta` descuenta devoluciones o queda en cero si se canceló.
- `totalNeto` multiplica el precio por las unidades netas.
- El `return` crea la respuesta y copia `getFormaPago()` para que la interfaz la muestre.

## 10. `servicioo/src/main/java/com/tiendasneto/ventas/controlador/ControladorVenta.java`

Recibe solicitudes HTTP de ventas, aplica reglas del negocio y las guarda mediante repositorios.

- Los imports y anotaciones iniciales configuran controlador, validación, seguridad y dependencias.
- `@PostMapping` registra una venta individual; el campo de pago se copia desde la solicitud y usa efectivo si no se recibió uno.
- `@PostMapping("/lote")` registra varias líneas en un solo cobro y asigna a cada línea el método indicado.
- Las rutas de devolución y cancelación actualizan el estado de ventas existentes.
- `@PutMapping("/{id}")` modifica una venta existente y solo actualiza `formaPago` si la solicitud trae un valor.
- Las respuestas se convierten con `RespuestaVenta.desde(...)`, manteniendo una forma común para el frontend.

## Recorrido de los datos

1. `FormularioVenta.jsx` recoge la forma de pago y la incluye en el envío.
2. `venta.js` normaliza campos en una venta individual; el carrito envía su propia solicitud múltiple.
3. `ControladorVenta.java` valida/guarda la forma de pago en `Venta.java`.
4. `RespuestaVenta.java` la devuelve, `TablaVentas.jsx` la muestra y `Aplicacion.jsx` la incluye en la exportación CSV.
5. Para acciones protegidas, `Aplicacion.jsx` abre `ConfirmacionAccion.jsx`; la huella es una simulación visual y la autorización real se comprueba con contraseña en el backend.
