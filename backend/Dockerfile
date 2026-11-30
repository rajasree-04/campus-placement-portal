# Stage 1: Compile the Spring Boot executable JAR.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml ./
RUN mvn -B -ntp dependency:go-offline
COPY src ./src
# Run the verified test suite in CI, not during image packaging.
# Full tests include Testcontainers and require a host Docker engine.
RUN mvn -B -ntp -Dmaven.test.skip=true package

# Stage 2: Run Java with a smaller runtime image.
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN groupadd --system app && useradd --system --gid app --home-dir /app app \
    && mkdir -p /app/private-resumes /app/logs && chown -R app:app /app
COPY --from=build --chown=app:app /build/target/*.jar /app/app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
