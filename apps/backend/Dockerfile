# Build stage - compile all modules
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy pom files first for better layer caching
COPY pom.xml .
COPY core/pom.xml ./core/pom.xml
COPY graph/pom.xml ./graph/pom.xml
COPY risk/pom.xml ./risk/pom.xml
COPY backend/pom.xml ./backend/pom.xml

# Download dependencies (cached layer)
RUN mvn dependency:go-offline -B -pl backend -am || true

# Copy source code
COPY core/src ./core/src
COPY graph/src ./graph/src
COPY risk/src ./risk/src
COPY backend/src ./backend/src

# Build the application
RUN mvn clean package -DskipTests -pl backend -am -B

# Runtime stage - minimal JRE
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Add non-root user for security
RUN apk add --no-cache curl && \
    addgroup -g 1001 appgroup && \
    adduser -u 1001 -G appgroup -D appuser

# Copy JAR from build stage
COPY --from=build /app/backend/target/backend-*.jar app.jar

# Set ownership
RUN chown -R appuser:appgroup /app
USER appuser

# JVM flags for containers
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
