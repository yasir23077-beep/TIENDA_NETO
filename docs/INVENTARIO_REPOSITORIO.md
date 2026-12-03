# Guía detallada del repositorio NETO Ventas

## Para qué sirve este documento

Este documento describe los archivos del proyecto de ventas: qué responsabilidad tienen, cómo se relacionan y qué partes son configuración, código, documentación o archivos generados. La revisión incluye los **120 archivos que Git registra actualmente**, además de los documentos nuevos que existen en la carpeta de trabajo pero todavía no están registrados en Git.

Git registra los cambios confirmados (commits) y los que se agregan al área de preparación. Un archivo que exista en la computadora no necesariamente está en Git. Por ejemplo, el archivo `.env` local y las dependencias descargadas no deben compartirse como código del repositorio.

## Qué hace el sistema

Es un prototipo web de punto de venta con interfaz React, API Java/Spring Boot y base MariaDB. Docker Compose coordina los tres servicios. La aplicación incluye venta de uno o varios artículos, consulta de tickets, inventario por sucursal, catálogo, usuarios, permisos, confirmaciones y bitácora.

El conector biométrico es un programa local opcional de Windows que se comunica con el lector ZKTeco. No corre dentro de Docker: el dispositivo está conectado a la computadora del usuario. La selección de tarjeta en una venta registra el método elegido, pero no hace un cargo bancario. El lector de código de barras y la impresora de tickets se consideran trabajo futuro para esta entrega.

## Cómo fluye una operación

1. El navegador carga la interfaz estática que sirve Nginx.
2. React solicita datos a las rutas `/api/...`; Nginx reenvía estas solicitudes al servicio Spring Boot.
3. Spring valida la sesión, los permisos y los datos, aplica las reglas de ventas o inventario y usa repositorios JPA.
4. MariaDB conserva usuarios, productos, sucursales, ventas, existencias, movimientos y auditoría en el volumen `mariadb_data`.
5. Para confirmaciones protegidas que usan huella, la página puede comunicarse con el conector local de Windows; la contraseña sigue validándose en el backend.

## Archivos de la raíz

| Archivo | Qué contiene y para qué sirve |
|---|---|
| `README.md` | Presentación general, objetivos, tecnologías, requisitos, pasos de ejecución, estructura, enlaces a documentos y notas del alcance académico. Es el punto de entrada para quien clona el proyecto. |
| `compose.yaml` | Define los servicios `database` (MariaDB), `backend` (Spring Boot) y `frontend` (Nginx). Declara puertos, variables de entorno, dependencia del backend respecto al estado saludable de la base y volumen persistente. |
| `.env.example` | Plantilla para crear el `.env` local. Incluye nombres de base, puertos y claves marcadoras que deben reemplazarse. No es el archivo donde guardar claves reales. |
| `.dockerignore` | Evita incluir en las imágenes archivos innecesarios o privados como `.env`, `.git`, dependencias, compilaciones previas, cachés y logs. |
| `.gitignore` | Indica a Git qué archivos locales no debe proponer para guardar, como `.env`, dependencias, artefactos compilados y archivos temporales. |
| `.gitattributes` | Configura atributos de Git para normalizar el tratamiento de archivos, especialmente finales de línea. |
| `runlogs/iniciar-backend.ps1` | Script de ayuda local para iniciar el backend durante desarrollo; no es el mecanismo principal de ejecución con Docker. |
| `.m2local/.locks/artifact~org.springframework.boot~spring-boot-starter-parent~pom~4.1.1.lock` | Archivo de bloqueo de caché de Maven. Está registrado en Git aunque no forma parte del código de la aplicación; no contiene reglas del sistema ni se necesita para ejecutarlo. |

## Frontend: `fronted/`

La interfaz está escrita con React y se compila con Vite. En Docker, los archivos compilados se sirven con Nginx.

### Configuración y archivos públicos

| Archivo | Qué contiene y para qué sirve |
|---|---|
| `fronted/package.json` | Nombre del paquete, comandos (`dev`, `build`, `lint`, `preview`) y dependencias de React, Bootstrap, Vite y Oxlint. |
| `fronted/package-lock.json` | Versiones precisas del árbol de dependencias de npm. Permite que `npm ci` instale de forma reproducible. |
| `fronted/vite.config.js` | Registra el complemento React, define opciones de compilación y configura el proxy `/api` del servidor de desarrollo hacia Spring Boot. |
| `fronted/index.html` | Documento HTML base en el que Vite monta la aplicación React. |
| `fronted/Dockerfile` | Construcción por etapas: Node instala dependencias y compila; la imagen final de Nginx sirve los estáticos sin incluir Node. |
| `fronted/nginx.conf` | Configura Nginx para servir la aplicación, reenviar `/api/` a `backend:8080` y enviar rutas de la SPA a `index.html`. |
| `fronted/README.md` | Instrucciones breves para ejecutar el frontend sin Docker y documentación de desarrollo. Contiene una referencia a un documento detallado en `servicioo/` que no aparece entre los archivos actuales. |
| `fronted/.gitignore` | Exclusiones específicas de Git para el módulo frontend, en especial dependencias y salidas de compilación. |
| `fronted/.oxlintrc.json` | Configuración del analizador Oxlint que se ejecuta mediante `npm run lint`. |
| `fronted/public/favicon.svg` | Icono de pestaña del navegador, copiado directamente a la salida de Vite. |
| `fronted/public/icons.svg` | Hoja de iconos SVG disponible para la interfaz. |

### Entrada y organización de la interfaz

| Archivo | Qué contiene y para qué sirve |
|---|---|
| `fronted/src/principal.jsx` | Punto de entrada de JavaScript: prepara React y monta el componente principal en el HTML. |
| `fronted/src/presentacion/Aplicacion.jsx` | Coordina pantallas, navegación, sesión, carga de datos, acciones y comunicación entre componentes y servicios. Es el componente principal de la aplicación. |
| `fronted/src/estilos/estilosBase.css` | Reglas visuales compartidas: tipografía, controles, colores, botones y estilos generales. |
| `fronted/src/estilos/estilosAplicacion.css` | Estilos de la estructura específica de la aplicación, como paneles, navegación y distribución de las pantallas. |
| `fronted/src/recursos/hero.png` | Imagen rasterizada usada como recurso visual de la interfaz. |
| `fronted/src/recursos/react.svg` | Gráfico SVG de React; recurso visual del proyecto. |
| `fronted/src/recursos/vite.svg` | Gráfico SVG de Vite; recurso visual incluido en el frontend. |
| `fronted/src/servicios/servicioo.code-workspace` | Archivo de espacio de trabajo del editor guardado dentro de la carpeta de servicios. No contiene una API ni lógica de ventas. |

### Componentes React

| Archivo | Qué muestra o resuelve |
|---|---|
| `fronted/src/presentacion/componentes/InicioSesion.jsx` | Formulario de acceso y presentación de los estados de autenticación. |
| `fronted/src/presentacion/componentes/FormularioVenta.jsx` | Pantalla de punto de venta: selección de sucursal, búsqueda/selección de artículos, carrito, cantidades, forma de pago y registro de la venta. |
| `fronted/src/presentacion/componentes/TablaVentas.jsx` | Historial de tickets y sus datos, con acciones que dependen del estado y permisos recibidos. |
| `fronted/src/presentacion/componentes/GestionInventario.jsx` | Consulta de existencias por tienda y controles para registrar movimientos de inventario. |
| `fronted/src/presentacion/componentes/GestionCatalogos.jsx` | Interfaz de administración de productos y sucursales. |
| `fronted/src/presentacion/componentes/AdministracionUsuarios.jsx` | Pantalla para consultar y administrar cuentas de usuarios del sistema. |
| `fronted/src/presentacion/componentes/TablaAuditoria.jsx` | Tabla de acciones registradas en la bitácora. |
| `fronted/src/presentacion/componentes/ConfirmacionAccion.jsx` | Diálogo para confirmar acciones sensibles. Presenta el flujo de huella cuando se requiere y solicita la contraseña que se valida en el servidor. |
| `fronted/src/presentacion/componentes/AvisoFlotante.jsx` | Mensajes temporales para confirmar acciones o informar errores al usuario. |
| `fronted/src/presentacion/componentes/Paginacion.jsx` | Controles reutilizables para navegar páginas de resultados. |
| `fronted/src/presentacion/componentes/LogoNeto.jsx` | Componente reutilizable para mostrar el logotipo o marca gráfica de la interfaz. |

### Servicios y modelos del frontend

| Archivo | Qué contiene y para qué sirve |
|---|---|
| `fronted/src/servicios/encabezadosSesion.js` | Prepara encabezados de solicitudes que dependen de la sesión y de la protección CSRF. |
| `fronted/src/servicios/errorApi.js` | Convierte respuestas fallidas del servidor en errores que la interfaz puede presentar. |
| `fronted/src/servicios/servicioAutenticacion.js` | Solicitudes de inicio/cierre de sesión, usuario actual y token CSRF. |
| `fronted/src/servicios/servicioVenta.js` | Solicitudes para crear, consultar, modificar, devolver o cancelar ventas/tickets. |
| `fronted/src/servicios/servicioInventario.js` | Consultas de existencias y solicitudes para registrar movimientos. |
| `fronted/src/servicios/servicioCatalogo.js` | Solicitudes de consulta y administración de productos y sucursales. |
| `fronted/src/servicios/servicioAdministracionUsuarios.js` | Solicitudes de lista, creación y actualización de usuarios. |
| `fronted/src/servicios/servicioAuditoria.js` | Obtención de registros de auditoría desde la API. |
| `fronted/src/servicios/exportarCsv.js` | Funciones para convertir información tabular y descargarla como archivo CSV. |
| `fronted/src/modelos/venta.js` | Normaliza campos de venta y calcula importes para el formulario antes de enviarlos. |
| `fronted/src/modelos/auditoria.js` | Funciones de normalización o presentación de los datos de auditoría. |

## Backend: `servicioo/`

La API utiliza Java, Spring Boot, Spring Security, Spring Data JPA y Maven. Los nombres de carpetas conservan el nombre `servicioo` tal como está en el repositorio.

### Configuración del módulo

| Archivo | Qué contiene y para qué sirve |
|---|---|
| `servicioo/pom.xml` | Descriptor Maven: versión de Java, Spring Boot y dependencias para web, validación, seguridad, JPA, MySQL y pruebas. |
| `servicioo/Dockerfile` | Compila el backend con Maven/Java y crea una imagen de ejecución Java más pequeña que ejecuta el JAR con un usuario sin privilegios. |
| `servicioo/.env.example` | Ejemplo de variables para ejecutar el backend fuera de Docker, conectado a una base local. No sustituye el `.env.example` raíz usado por Compose. |
| `servicioo/.gitignore` | Exclusiones Git propias del backend, como `target/` y archivos locales de Maven/IDE. |
| `servicioo/.gitattributes` | Atributos Git para mantener consistentes los archivos del módulo. |
| `servicioo/mvnw` | Wrapper Maven para shells Unix; facilita invocar Maven con la versión configurada sin depender de una instalación global. |
| `servicioo/mvnw.cmd` | Wrapper Maven equivalente para Windows y CMD/PowerShell. |
| `servicioo/.mvn/wrapper/maven-wrapper.properties` | Configura la distribución de Maven que descargan los wrappers. |
| `servicioo/src/main/resources/application.properties` | Configuración de Spring: conexión SQL mediante variables de entorno, JPA/Hibernate, origen del frontend, cuentas de demo y opciones de cookie de sesión. |
| `servicioo/src/main/java/com/tiendasneto/ventas/AplicacionVentasNeto.java` | Clase de arranque de Spring Boot; inicia el contexto y los componentes del backend. |
| `servicioo/src/test/java/com/tiendasneto/ventas/PruebasAplicacionVentasNetoTests.java` | Prueba de contexto que comprueba que la aplicación Spring pueda iniciar dentro del entorno de pruebas. |

### Configuración y seguridad (`configuracion/`)

| Archivo | Qué contiene y para qué sirve |
|---|---|
| `servicioo/src/main/java/com/tiendasneto/ventas/configuracion/ConfiguracionSeguridad.java` | Define la seguridad HTTP, autenticación por sesión, permisos, CSRF, CORS/origen permitido y respuestas de acceso. |
| `servicioo/src/main/java/com/tiendasneto/ventas/configuracion/ServicioDetallesUsuario.java` | Adapta las cuentas guardadas para que Spring Security las use al autenticar y revisar roles. |
| `servicioo/src/main/java/com/tiendasneto/ventas/configuracion/UsuariosIniciales.java` | Crea las cuentas demo configuradas si están habilitadas y aún no existen en la base. |
| `servicioo/src/main/java/com/tiendasneto/ventas/configuracion/CatalogoInicial.java` | Carga productos, sucursales, existencias y tickets ficticios iniciales con lógica para evitar duplicarlos al reiniciar. |

### Controladores REST (`controlador/`)

| Archivo | Qué rutas o comportamiento coordina |
|---|---|
| `servicioo/src/main/java/com/tiendasneto/ventas/controlador/ControladorAutenticacion.java` | Rutas de sesión: obtener CSRF, iniciar sesión, consultar el usuario actual y cerrar sesión (`/api/auth`). |
| `servicioo/src/main/java/com/tiendasneto/ventas/controlador/ControladorVenta.java` | Rutas para consultar, registrar, modificar, devolver y cancelar ventas (`/api/ventas`), incluyendo tickets de varios artículos. |
| `servicioo/src/main/java/com/tiendasneto/ventas/controlador/ControladorProducto.java` | Consulta y administración de productos (`/api/productos`). |
| `servicioo/src/main/java/com/tiendasneto/ventas/controlador/ControladorSucursal.java` | Consulta, alta y baja lógica/administración de sucursales (`/api/sucursales`). |
| `servicioo/src/main/java/com/tiendasneto/ventas/controlador/ControladorInventario.java` | Consulta de existencias y registro de movimientos (`/api/inventario`). |
| `servicioo/src/main/java/com/tiendasneto/ventas/controlador/ControladorAdministracionUsuarios.java` | Consulta, alta y actualización de usuarios del sistema (`/api/usuarios`) según permisos. |
| `servicioo/src/main/java/com/tiendasneto/ventas/controlador/ControladorAuditoria.java` | Consulta de eventos de auditoría (`/api/auditoria`). |
| `servicioo/src/main/java/com/tiendasneto/ventas/controlador/ManejadorExcepcionesApi.java` | Traduce excepciones de API a respuestas HTTP con mensajes estructurados que el frontend puede interpretar. |

### Reglas de negocio (`servicio/`)

| Archivo | Qué contiene y para qué sirve |
|---|---|
| `servicioo/src/main/java/com/tiendasneto/ventas/servicio/ServicioInventario.java` | Reglas para consultar/actualizar existencias, validar movimientos y asociarlos a sucursales/productos. |
| `servicioo/src/main/java/com/tiendasneto/ventas/servicio/ServicioAuditoria.java` | Registra acciones relevantes con usuario, rol, hora, entidad y detalle. |
| `servicioo/src/main/java/com/tiendasneto/ventas/servicio/ServicioConfirmacionContrasena.java` | Comprueba la contraseña de la sesión para confirmar operaciones que requieren una verificación adicional. |

### Entidades de base de datos (`modelo/`)

| Archivo | Tabla o concepto que representa |
|---|---|
| `servicioo/src/main/java/com/tiendasneto/ventas/modelo/UsuarioSistema.java` | Cuenta del sistema: nombre de acceso, nombre visible, contraseña codificada, rol y estado. |
| `servicioo/src/main/java/com/tiendasneto/ventas/modelo/Producto.java` | Producto del catálogo: código, nombre, categoría, precio y estado. |
| `servicioo/src/main/java/com/tiendasneto/ventas/modelo/Sucursal.java` | Tienda/sucursal con código, nombre y estado. |
| `servicioo/src/main/java/com/tiendasneto/ventas/modelo/Venta.java` | Línea o registro de venta: producto, cantidad, importe, fecha, sucursal, estado, devoluciones y método de pago. |
| `servicioo/src/main/java/com/tiendasneto/ventas/modelo/Existencia.java` | Saldo de inventario para una combinación de producto y sucursal. |
| `servicioo/src/main/java/com/tiendasneto/ventas/modelo/MovimientoInventario.java` | Registro de entradas/salidas de inventario, con producto, sucursal, cantidad, usuario y fecha. |
| `servicioo/src/main/java/com/tiendasneto/ventas/modelo/RegistroAuditoria.java` | Evento de bitácora con fecha, usuario, rol, acción, entidad, detalle y sucursal. |

### Repositorios (`repositorio/`)

Los repositorios extienden Spring Data JPA para consultar y guardar entidades sin escribir manualmente las operaciones SQL comunes.

| Archivo | Entidad que consulta o guarda |
|---|---|
| `servicioo/src/main/java/com/tiendasneto/ventas/repositorio/RepositorioUsuarioSistema.java` | Usuarios y búsquedas necesarias para autenticación/administración. |
| `servicioo/src/main/java/com/tiendasneto/ventas/repositorio/RepositorioProducto.java` | Productos del catálogo y búsquedas por código/nombre. |
| `servicioo/src/main/java/com/tiendasneto/ventas/repositorio/RepositorioSucursal.java` | Sucursales. |
| `servicioo/src/main/java/com/tiendasneto/ventas/repositorio/RepositorioVenta.java` | Ventas, historial y consultas específicas de tickets. |
| `servicioo/src/main/java/com/tiendasneto/ventas/repositorio/RepositorioExistencia.java` | Saldos por producto y sucursal. |
| `servicioo/src/main/java/com/tiendasneto/ventas/repositorio/RepositorioMovimientoInventario.java` | Movimientos de inventario. |
| `servicioo/src/main/java/com/tiendasneto/ventas/repositorio/RepositorioAuditoria.java` | Registros de auditoría. |

### Objetos de entrada de la API (`transferencia/solicitud/`)

Estos objetos reciben y validan el JSON que manda la interfaz antes de que el controlador lo procese.

| Archivo | Datos de entrada |
|---|---|
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/solicitud/SolicitudInicioSesion.java` | Usuario y contraseña para iniciar sesión. |
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/solicitud/SolicitudVenta.java` | Datos de una venta individual, cantidad, sucursal y forma de pago. |
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/solicitud/SolicitudVentaMultiple.java` | Sucursal, forma de pago y lista de detalles para un ticket con varios artículos. |
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/solicitud/SolicitudDevolucionVenta.java` | Cantidad y motivo asociados a una devolución. |
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/solicitud/SolicitudCancelacionVenta.java` | Motivo de cancelación de una venta. |
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/solicitud/SolicitudProducto.java` | Código, nombre, categoría, precio y estado para crear o actualizar un producto. |
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/solicitud/SolicitudSucursal.java` | Código, nombre y estado para administrar una sucursal. |
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/solicitud/SolicitudMovimientoInventario.java` | Producto, sucursal, cantidad, tipo de movimiento y observación. |
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/solicitud/SolicitudUsuario.java` | Datos de creación de una cuenta, como usuario, nombre, clave y rol. |
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/solicitud/SolicitudActualizacionUsuario.java` | Campos modificables de una cuenta, como nombre, rol, estado o contraseña según el flujo. |

### Objetos de salida de la API (`transferencia/respuesta/`)

Estos registros seleccionan los campos que la API devuelve al navegador, separados de las entidades internas.

| Archivo | Datos de salida |
|---|---|
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/respuesta/RespuestaUsuario.java` | Identidad y rol resumidos para la sesión del usuario actual. |
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/respuesta/RespuestaUsuarioAdministrador.java` | Datos de cuenta para la pantalla administrativa, sin exponer la contraseña codificada. |
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/respuesta/RespuestaProducto.java` | Campos visibles de un producto. |
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/respuesta/RespuestaSucursal.java` | Campos visibles de una sucursal. |
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/respuesta/RespuestaExistencia.java` | Existencia de un producto en una sucursal, con información útil para la tabla de inventario. |
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/respuesta/RespuestaVenta.java` | Ticket/venta presentada al frontend, incluidos importes, estado, devoluciones y forma de pago. |
| `servicioo/src/main/java/com/tiendasneto/ventas/transferencia/respuesta/RespuestaAuditoria.java` | Campos de un evento de auditoría presentados en la bitácora. |

## Conector local de huella: `fingerprint-bridge/`

Este módulo permite que el navegador se comunique con el dispositivo ZKTeco instalado en la computadora local. Usa el control ActiveX del SDK del fabricante en Windows de 32 bits y ejecuta la comparación localmente. La plantilla biométrica se protege con DPAPI para el usuario de Windows y no se manda a Docker ni a la API.

| Archivo | Qué contiene y para qué sirve |
|---|---|
| `fingerprint-bridge/LEEME.md` | Requisitos y pasos para instalar el SDK, reservar el puerto local, compilar, iniciar y registrar una huella. También explica límites y solución de problemas. |
| `fingerprint-bridge/BiometriaLocal.cs` | Aplicación Windows Forms del conector: controla el sensor ActiveX, registra/verifica localmente la huella y atiende solicitudes locales del navegador. |
| `fingerprint-bridge/InstalarPermisoLocal.ps1` | Agrega con `netsh` el permiso URL (URL ACL) para que el usuario actual pueda escuchar en `127.0.0.1:8765`; requiere PowerShell como administrador una vez. |
| `fingerprint-bridge/Compilar.ps1` | Localiza `biokey.ocx`, genera las clases .NET de interoperabilidad con AxImp y compila el puente como ejecutable x86. Requiere Windows SDK y herramientas de .NET Framework. |
| `fingerprint-bridge/Iniciar.ps1` | Abre el ejecutable ya compilado del puente desde la carpeta correcta. |

Los `.dll` y `.exe` generados por este proceso están excluidos de Git. Por eso, en otra computadora se compila de nuevo después de instalar el SDK compatible.

## Documentación, recursos y pruebas

| Archivo | Qué contiene y para qué sirve |
|---|---|
| `docs/README.md` | Índice de documentos del proyecto y notas sobre entregables/documentación pendiente. |
| `docs/DOCKER.md` | Requisitos, configuración `.env`, inicio, puertos, comandos, flujo entre contenedores y persistencia. |
| `docs/ENTREGA_DOCKER.md` | Pasos para clonar el repositorio, crear configuración local, iniciar Docker y mostrar datos demo en otra computadora. |
| `docs/AVANCES_PROYECTO_PRESENTACION.md` | Resumen de avances, cambios funcionales y sugerencia de exposición. Contiene una descripción histórica de funcionalidades; verificar sus notas biométricas contra el estado actual del conector. |
| `docs/GUIA_CODIGO_AVANCES.md` | Guía comentada de varios archivos específicos y del recorrido de datos. Es una guía parcial, no un inventario de todo el repositorio. |
| `docs/GUIA_EXPOSICION.md` | Guion breve para exponer, hechos del alcance y respuestas a preguntas probables. |
| `docs/crear_presentacion.py` | Código Python que construye las diapositivas editables en PowerPoint mediante `python-pptx`. La salida se guarda junto a este script. |
| `docs/PRESENTACION_SISTEMA_VENTAS_NETO_ACTUALIZADA.pptx` | Presentación de 12 diapositivas actualizada para explicar las dificultades reportadas del sistema anterior, el prototipo, sus límites y los dispositivos realmente utilizados. |
| `docs/PRESENTACION_SISTEMA_VENTAS_NETO.pptx` | Versión previa de la presentación. Puede diferir de la versión actualizada. |
| `tests/README.md` | Describe la prueba automatizada de arranque y enumera casos funcionales que aún deben ejecutarse y documentarse con resultados reales. |
| `data/database/README.md` | Explica que Hibernate crea/actualiza el esquema desde las entidades y que MariaDB persiste en un volumen Docker; no hay scripts SQL de creación versionados. |
| `assets/capturas/README.md` | Indica qué capturas se recomienda colocar y recuerda revisar que no incluyan claves o información privada. La carpeta no contiene capturas propias en el inventario actual. |
| `build-check/favicon.svg` | Copia de un icono SVG que se encuentra en la carpeta `build-check`; archivo de recurso estático, no es una parte esencial del código fuente. |
| `build-check/icons.svg` | Copia de una hoja SVG de iconos en `build-check`; recurso estático registrado. |

## Archivos de la carpeta de trabajo que todavía no están en Git

Al momento de crear esta guía, estos archivos aparecen en la computadora como cambios nuevos o modificados. Para que estén en el repositorio remoto, primero deben agregarse, confirmarse en un commit y luego subirse. Esta guía no realiza esas acciones.

| Archivo | Estado y propósito |
|---|---|
| `.gitignore` | Modificado localmente; la versión de trabajo agrega exclusiones relacionadas con credenciales, compilaciones y archivos generados. |
| `README.md` | Modificado localmente; incluye documentación y el enlace a la presentación actualizada. |
| `docs/GUIA_CODIGO_AVANCES.md` | Nuevo en la carpeta de trabajo; explicación comentada de algunos archivos de código. |
| `docs/GUIA_EXPOSICION.md` | Nuevo en la carpeta de trabajo; guion de presentación oral. |
| `docs/crear_presentacion.py` | Nuevo en la carpeta de trabajo; generador de la presentación. |
| `docs/PRESENTACION_SISTEMA_VENTAS_NETO_ACTUALIZADA.pptx` | Nuevo en la carpeta de trabajo; PowerPoint revisado. |
| `docs/PRESENTACION_SISTEMA_VENTAS_NETO.pptx` | Nuevo en la carpeta de trabajo; archivo previo de PowerPoint. |
| `docs/~$PRESENTACION_SISTEMA_VENTAS_NETO_ACTUALIZADA.pptx` | Archivo temporal de bloqueo creado por PowerPoint cuando el documento está abierto. No debe agregarse a Git ni entregarse. |
| `docs/INVENTARIO_REPOSITORIO.md` | Este documento. Se crea como parte de la solicitud actual y todavía debe agregarse a Git si se quiere incluir en el remoto. |

## Archivos locales que normalmente no se comparten

| Ruta o patrón | Motivo |
|---|---|
| `.env` | Configuración privada local. Git y Docker deben excluirlo; se crea copiando `.env.example` y se completa solo en cada computadora. |
| `fronted/node_modules/`, `fronted/dist/`, `servicioo/target/` | Dependencias y salidas de compilación; se vuelven a producir con npm/Maven o al construir Docker. |
| `.m2local/` (salvo el archivo de bloqueo que hoy quedó rastreado) | Caché local de Maven; no es código fuente y no se necesita entregar. |
| `runlogs/*.log` | Salida de ejecución local, útil para depurar pero no para distribuir el proyecto. |
| `fingerprint-bridge/*.dll` y `fingerprint-bridge/*.exe` | Artefactos binarios locales del SDK y del compilador; el receptor debe compilar el conector en su Windows con el SDK instalado. |
| `docs/~$*.pptx` | Bloqueos temporales de Microsoft Office; no son documentos de presentación. |

## Cómo se construye y se ejecuta

Desde la carpeta raíz, se crea primero la configuración local y luego se construyen los tres servicios:

```powershell
Copy-Item .\.env.example .\.env
# Edita .env y cambia los valores de ejemplo por claves locales.
docker compose up --build -d
```

La interfaz se abre normalmente en `http://localhost:5174`. Los puertos y las credenciales se explican en `docs/DOCKER.md` y `docs/ENTREGA_DOCKER.md`. La base de demostración se crea a partir del código de inicialización del backend; los datos guardados después residen en un volumen Docker, no en Git.

## Observaciones importantes sobre el estado del repositorio

- La descripción de Git muestra **120 archivos registrados** y, además, varios documentos y cambios locales pendientes. La lista puede cambiar después de agregar o quitar archivos.
- `docs/GUIA_CODIGO_AVANCES.md` y `fronted/README.md` no están totalmente sincronizados: el README del frontend apunta a un documento detallado dentro de `servicioo/`, pero esa ruta no aparece en los archivos actuales.
- La guía de avances contiene referencias históricas que pueden describir la huella como simulación. El conector actual es un módulo local aparte; para afirmar integración completa en ventas todavía se debe verificar el recorrido extremo a extremo en cada computadora.
- El sistema se entrega como código de Git y configuración; Docker construye contenedores en la computadora que lo ejecuta. Git no almacena el volumen de base de datos ni sus ventas locales.
- No se debe afirmar que el prototipo elimina las caídas del sistema actual: Compose permite levantar una instancia de demostración, pero el proyecto no incluye alta disponibilidad ni modo sin conexión.
