# ---- Build stage ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Cache dependencies separately from source for faster rebuilds
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# ---- Runtime stage ----
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Explicitly install wget: used by docker-compose.yml's healthcheck to
# probe /actuator/health. Not guaranteed to be present on this base image
# (Temurin's alpine variant has trimmed BusyBox utilities in some builds),
# so it's installed here rather than assumed.
RUN apk add --no-cache wget

# Run as a non-root user
RUN addgroup -S spring && adduser -S spring -G spring

COPY --from=build /app/target/*.jar app.jar

RUN chown spring:spring app.jar
USER spring:spring

# Render (and most container platforms) inject PORT at runtime; the app
# reads it via server.port=${PORT:8080} (application-prod.properties).
ENV SPRING_PROFILES_ACTIVE=prod
ENV PORT=8080
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
