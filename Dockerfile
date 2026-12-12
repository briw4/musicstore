# Build stage: compile the application and package the JAR
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

COPY backend/mvnw backend/pom.xml ./
COPY backend/.mvn .mvn
RUN ./mvnw -B dependency:go-offline

COPY backend/src src
RUN ./mvnw -B -DskipTests package

# Runtime stage: only the Java runtime and the JAR
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN useradd --system --no-create-home musicstore \
    && mkdir data \
    && chown musicstore data

COPY --from=build /workspace/target/musicstore-0.0.1-SNAPSHOT.jar app.jar

USER musicstore
VOLUME /app/data
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
