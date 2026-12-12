# Frontend stage: build the Angular site
FROM node:24-slim AS frontend
WORKDIR /frontend

COPY frontend/package.json frontend/package-lock.json frontend/.npmrc ./
RUN npm ci --no-audit --no-fund

COPY frontend/ ./
RUN npm run build

# Build stage: compile the application and package the JAR with the site
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

COPY backend/mvnw backend/pom.xml ./
COPY backend/.mvn .mvn
RUN ./mvnw -B dependency:go-offline

COPY backend/src src
COPY --from=frontend /frontend/dist/musicstore/browser src/main/resources/static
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
