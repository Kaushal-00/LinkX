# Stage 1: Build React Frontend

FROM node:22-alpine AS frontend-build

WORKDIR /app

COPY frontend/package*.json ./

RUN npm ci

COPY frontend/ .

RUN npm run build


# Stage 2: Build Spring Boot Backend

FROM eclipse-temurin:25-jdk AS backend-build

WORKDIR /app

COPY backend/ .

# Make Maven Wrapper executable on Linux

RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

# Copy React production build into Spring Boot

COPY --from=frontend-build /app/dist/ ./src/main/resources/static/

# Build executable JAR

RUN ./mvnw clean package -DskipTests


# Stage 3: Run LinkX Application

FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=backend-build /app/target/linkx-backend-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]