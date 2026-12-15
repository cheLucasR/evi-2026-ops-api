# Etapa 1: Compilación del JAR con Maven + JDK 17
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

# Etapa 2: Ejecución liviana con JRE 17 y usuario sin privilegios
FROM eclipse-temurin:17-jre-jammy AS runtime
WORKDIR /app

RUN addgroup --system appgroup && adduser --system --ingroup appgroup appuser

COPY --from=build /app/target/*.jar app.jar
RUN chown appuser:appgroup /app/app.jar
USER appuser

EXPOSE 8083
ENTRYPOINT ["java", "-jar", "/app/app.jar"]