# syntax=docker/dockerfile:1
# ============================================================
# Imagen unica: Angular compilado dentro del JAR de Spring Boot
# Render construye esta imagen en cada despliegue.
# ============================================================

# ---------- Etapa 1: compilar Angular ----------
FROM node:22-bookworm-slim AS frontend-build
WORKDIR /build
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npx ng build --configuration production

# ---------- Etapa 2: compilar Spring Boot con el Angular dentro ----------
FROM maven:3.9-eclipse-temurin-17 AS backend-build
WORKDIR /build
COPY backend/ ./
COPY --from=frontend-build /build/dist/botica-frontend/browser/ ./src/main/resources/static/
RUN mvn -B -DskipTests clean package

# ---------- Etapa 3: imagen final (solo JRE + JAR) ----------
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=backend-build /build/target/botica-backend-0.0.1-SNAPSHOT.jar app.jar

# Render inyecta PORT. El heap se limita solo para el plan Free (512 MB).
ENV JAVA_OPTS="-XX:MaxRAMPercentage=55 -XX:+ExitOnOutOfMemoryError"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
