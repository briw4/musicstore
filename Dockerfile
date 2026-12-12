# Build stage: compile the application and package the JAR
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw -B dependency:go-offline

COPY src src
RUN ./mvnw -B -DskipTests package

# Runtime stage: only the Java runtime and the JAR
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/target/musicstore-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
