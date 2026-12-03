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

## Pendientes de entrega escolar

- Reporte formal en PDF con portada, introducción, desarrollo, conclusiones y referencias, según el formato del profesor.
- Capturas propias de la aplicación y de `docker compose ps` en `assets/capturas/`.
- Completar o confirmar los datos institucionales, integrantes y requisitos particulares que indique el profesor.

Los manuales y diagramas describen el código y la configuración actuales. Las capturas no se inventan: deben tomarse desde una ejecución real del sistema.

## Seguridad

La plantilla `.env.example` contiene marcadores; `.env` con claves reales debe permanecer local y fuera de Git. No publiques archivos de huellas ni respaldos con información personal.
