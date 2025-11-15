# Multi-stage Dockerfile para fireShareU
# Stage 1: Build - Compila el proyecto con Maven
FROM maven:3.9.6-eclipse-temurin-17 AS build

WORKDIR /app

# Copia archivos de configuración de Maven
COPY pom.xml .

# Descarga dependencias (se cachea si pom.xml no cambia)
RUN mvn dependency:go-offline -B

# Copia el código fuente
COPY src ./src

# Compila el proyecto y genera el JAR
RUN mvn clean package -DskipTests

# Stage 2: Runtime - Ejecuta la aplicación
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copia el JAR desde el stage de build
COPY --from=build /app/target/*.jar app.jar

# Crea directorio para archivos subidos
RUN mkdir -p /app/uploads

# Expone el puerto 8080
EXPOSE 8080

# Comando para ejecutar la aplicación
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=docker"]
