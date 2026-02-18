# ══════════════════════════════════════════════
#  YourVoic — Multi-stage Docker Build
# ══════════════════════════════════════════════

# ── Stage 1: Build with Maven ──
FROM maven:3.9-eclipse-temurin-11 AS builder

WORKDIR /app

# Copy pom.xml first for dependency caching
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build
COPY src ./src
RUN mvn package -DskipTests -B

# ── Stage 2: Lightweight runtime ──
FROM eclipse-temurin:11-jre-alpine

WORKDIR /app

# Copy the fat JAR from builder
COPY --from=builder /app/target/voice-api-client-1.0-SNAPSHOT.jar app.jar

# Expose the web server port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
