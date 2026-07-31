# ============================================================
# FitMind AI backend - production image (JDK 21)
# ============================================================
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Cache dependencies first
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline || true

# Build the Spring Boot fat jar
COPY src ./src
RUN mvn -q -DskipTests package

# ---- runtime image ----
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENV JAVA_OPTS="-Xms256m -Xmx512m"

# All config comes from environment variables (see application-prod.yml)
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
