# Stage 1: Build Spring Boot JAR with Maven + Java 17
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package

# Stage 2: Lightweight Java 17 runtime tuned for 512 MB free-tier containers
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

# Respect Render's dynamic PORT env var (falls back to 8080 locally)
ENTRYPOINT ["sh", "-c", "exec java -XX:+UseSerialGC -Xmx350m -Dserver.port=${PORT:-8080} -jar app.jar"]
