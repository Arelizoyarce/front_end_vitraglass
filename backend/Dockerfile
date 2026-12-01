# ==============================================================================
# Dockerfile - Vitraglass System Backend
# Spring Boot 4 + Java 17 + Eclipse Temurin Alpine Multi-stage Build
# Compatible con Docker Compose local y despliegue directo en Railway (Root: /backend)
# ==============================================================================

# ------------------------------------------------------------------------------
# Etapa 1: Build & Compilation (Maven 3.9 + JDK 17 Alpine)
# ------------------------------------------------------------------------------
FROM maven:3.9.9-eclipse-temurin-17-alpine AS builder

WORKDIR /build

# Pre-descarga de dependencias en capa cacheada
COPY pom.xml ./
RUN mvn dependency:go-offline -B || true

# Compilación y empaquetado del artefacto JAR ejecutable
COPY src ./src
RUN mvn clean package -DskipTests -B

# ------------------------------------------------------------------------------
# Etapa 2: Runtime Optimizado (JRE 17 Alpine Minimal)
# ------------------------------------------------------------------------------
FROM eclipse-temurin:17-jre-alpine AS runner

WORKDIR /app

# Usuario no privilegiado (principio de mínimo privilegio en contenedores)
RUN addgroup -S spring && adduser -S spring -G spring

COPY --from=builder --chown=spring:spring /build/target/*.jar app.jar

USER spring:spring

ENV SERVER_PORT=8080
EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --retries=3 --start-period=45s \
  CMD sh -c 'wget -q -O - "http://127.0.0.1:${PORT:-${SERVER_PORT:-8080}}/actuator/health" | grep -q "\"status\":\"UP\"" || exit 1'

ENTRYPOINT ["sh", "-c", "exec java -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom -jar app.jar"]
