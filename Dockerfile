FROM maven:3.9-eclipse-temurin-21-noble AS build

WORKDIR /workspace

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src/ src/
RUN mvn -B -DskipTests package \
    && cp target/*.jar /workspace/app.jar

FROM eclipse-temurin:21-jre-noble

WORKDIR /app

COPY --from=build --chown=10001:10001 /workspace/app.jar /app/app.jar
USER 10001:10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
