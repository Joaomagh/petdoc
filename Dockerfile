# syntax=docker/dockerfile:1
# =============================================================================
# PetDoc — imagem única: Angular (estático) servido pelo Spring Boot.
# Funciona em amd64 e arm64 (ex.: VM Ampere da Oracle Cloud Free Tier).
# =============================================================================

# ---------- 1) Build do frontend Angular -------------------------------------
FROM node:24-alpine AS frontend
WORKDIR /build/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npx ng build --configuration production

# ---------- 2) Build do backend com o front embutido -------------------------
FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /build/backend
COPY backend/pom.xml ./
RUN mvn -B -q dependency:go-offline
COPY backend/src ./src
COPY --from=frontend /build/frontend/dist/petdoc/browser/ ./src/main/resources/static/
RUN mvn -B -q package -DskipTests

# ---------- 3) Imagem final (somente JRE) ------------------------------------
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system petdoc && useradd --system --gid petdoc petdoc

COPY --from=backend /build/backend/target/petdoc.jar app.jar
USER petdoc

ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"

EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD curl -fsS http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
