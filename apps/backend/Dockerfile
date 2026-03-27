# Build stage - compile all modules
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY core ./core
COPY graph ./graph
COPY risk ./risk
COPY backend ./backend
RUN mvn clean package -DskipTests -pl backend -am

# Runtime stage - minimal JRE
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/backend/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
