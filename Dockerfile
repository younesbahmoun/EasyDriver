# Stage 1: Build the application with Java 21
FROM eclipse-temurin:21-jdk as builder

WORKDIR /app

# Copy Maven wrapper and configuration first for layer caching
COPY .mvn .mvn
COPY mvnw .
COPY pom.xml .

# Make mvnw executable and download dependencies
RUN chmod +x mvnw
RUN ./mvnw dependency:go-offline -q

# Copy source code and build
COPY src ./src
RUN ./mvnw package -q -DskipTests

# Stage 2: Run the application with Java 21 JRE
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy the built JAR from the builder stage
COPY --from=builder /app/target/*.jar app.jar

# Expose the application port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
