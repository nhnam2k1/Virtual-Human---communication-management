# ---- Stage 1: Build the JAR ----
FROM gradle:8.13-jdk17-alpine AS build
WORKDIR /build
COPY . .
RUN gradle clean bootJar --no-daemon

# ---- Stage 2: Create final image ----
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app

# Copy only the final JAR
COPY --from=build /build/build/libs/*.jar app.jar

# Expose default Spring Boot port
EXPOSE 8080

# Run the app
ENTRYPOINT ["java", "-jar", "app.jar"]
