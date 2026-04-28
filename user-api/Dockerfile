
# Usamos una imagen base con las herramientas necesarias (Maven y JDK 21) y le asignamos el alias 'builder'.
FROM maven:3.9.6-eclipse-temurin-21 AS builder
# Establecemos el directorio de trabajo dentro del contenedor.
WORKDIR /app
# Copiamos el archivo de configuración del proyecto.
COPY pom.xml .
# Descargamos las dependencias del proyecto de forma independiente para aprovechar el caché de capas de Docker.
RUN mvn dependency:go-offline
# Copiamos el código fuente al contenedor.
COPY src ./src
# Compilamos el proyecto omitiendo las pruebas unitarias.
RUN mvn clean package -DskipTests



# Usamos una imagen ligera de JRE para el despliegue.
FROM eclipse-temurin:21-jre
WORKDIR /work/
# Copiamos los artefactos compilados del contenedor builder al contenedor de ejecución.
COPY --from=builder /app/target/quarkus-app/lib/ /work/lib/
COPY --from=builder /app/target/quarkus-app/*.jar /work/
COPY --from=builder /app/target/quarkus-app/app/ /work/app/
COPY --from=builder /app/target/quarkus-app/quarkus/ /work/quarkus/

EXPOSE 8080
CMD ["java", "-jar", "quarkus-run.jar"]
