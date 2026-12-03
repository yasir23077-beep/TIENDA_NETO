# Documentación del proyecto

## Manuales y diagramas

- [Manual de usuario](MANUAL_USUARIO.md): acceso al sistema, ventas, inventario, catálogos, usuarios e historial.
- [Manual técnico](MANUAL_TECNICO.md): arquitectura, configuración, API, base de datos, Docker y solución de problemas.
- [Diagramas del sistema](DIAGRAMAS.md): arquitectura, casos de uso y modelo de datos.

## Docker y exposición

- [Guía de Docker](DOCKER.md): configuración, inicio y administración local de contenedores.
- [Guía de entrega Docker](ENTREGA_DOCKER.md): pasos para que otra persona clone y ejecute el proyecto.
- [Guía para exponer](GUIA_EXPOSICION.md) y [avances de presentación](AVANCES_PROYECTO_PRESENTACION.md).
- Presentaciones: [actualizada](PRESENTACION_SISTEMA_VENTAS_NETO_ACTUALIZADA.pptx) y [anterior](PRESENTACION_SISTEMA_VENTAS_NETO.pptx).
- [Inventario detallado del repositorio](INVENTARIO_REPOSITORIO.md).
- [Esquema SQL de la base de datos](../data/database/esquema_tienda_neto.sql) y [notas de persistencia](../data/database/README.md).
- [Reporte del proyecto (PDF)](REPORTE_PROYECTO.pdf), [fuente editable](REPORTE_PROYECTO.md) y [script de exportación](exportar_reporte_pdf.py). Completa la portada y vuelve a generarlo con `python docs/exportar_reporte_pdf.py`.

## Pendientes de entrega escolar

- Completar los campos de portada del reporte PDF con los datos definitivos del equipo y exportar de nuevo tras los cambios.
- Completar o confirmar los datos institucionales, integrantes y requisitos particulares que indique el profesor.

El reporte PDF ya está generado. Antes de entregar, completa en la fuente Markdown los campos entre corchetes, confirma los datos y vuelve a generarlo con el comando indicado arriba.

Los manuales y diagramas describen el código y la configuración actuales. Las [capturas y sus descripciones](../assets/capturas/README.md) incluyen evidencia de Docker, de la aplicación y del conector ZK.

## Seguridad

La plantilla `.env.example` contiene marcadores; `.env` con claves reales debe permanecer local y fuera de Git. No publiques archivos de huellas ni respaldos con información personal.
