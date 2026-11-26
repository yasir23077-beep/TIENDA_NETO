# Etapa de compilacion: Maven empaqueta el backend con la version de Java del proyecto.
FROM maven:3.10.0-eclipse-temurin-25 AS build
# Directorio de trabajo aislado dentro de la imagen temporal de compilacion.
WORKDIR /workspace
# Copia el descriptor y el codigo del backend desde el contexto raiz de Compose.
COPY servicioo/pom.xml ./pom.xml
COPY servicioo/src ./src
# Genera el JAR; se omiten las pruebas automatizadas durante esta construccion Docker.
RUN mvn -B -DskipTests package

# Etapa final: solo necesita el runtime Java, no Maven ni el codigo fuente.
FROM eclipse-temurin:25-jre
WORKDIR /app
# Crea usuario sin privilegios de administrador para ejecutar la aplicacion.
RUN useradd --system --uid 10001 appuser
# Toma el JAR creado en la primera etapa y asigna su propiedad al usuario de ejecucion.
COPY --from=build --chown=appuser:appuser /workspace/target/neto-ventas-0.0.1-SNAPSHOT.jar /app/app.jar
USER appuser
# Puerto interno del servidor Spring Boot; compose.yaml publica el puerto del host 8081.
EXPOSE 8080
# Comando que inicia Spring Boot cuando se levanta el contenedor.
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
