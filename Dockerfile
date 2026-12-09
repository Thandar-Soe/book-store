# --- Build stage ---
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

COPY pom.xml ./
COPY domain/pom.xml ./domain/pom.xml
COPY commons/pom.xml ./commons/pom.xml
COPY admin-api/pom.xml ./admin-api/pom.xml
COPY user-api/pom.xml ./user-api/pom.xml
RUN mvn -B -DskipTests -pl user-api -am dependency:go-offline

COPY domain/src ./domain/src
COPY commons/src ./commons/src
COPY admin-api/src ./admin-api/src
COPY user-api/src ./user-api/src
RUN mvn -B -DskipTests -pl user-api -am package

# --- Runtime stage ---
FROM eclipse-temurin:25-jre
WORKDIR /app

RUN groupadd -r appgroup && useradd -r -g appgroup appuser \
    && mkdir -p /app/uploads/books \
    && chown -R appuser:appgroup /app

COPY --from=build --chown=appuser:appgroup /app/user-api/target/user-api-*.jar /app/app.jar

USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]