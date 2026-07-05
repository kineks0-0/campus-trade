# syntax=docker/dockerfile:1.7

FROM eclipse-temurin:25-jdk AS build

WORKDIR /workspace
COPY gradlew settings.gradle.kts build.gradle.kts gradle.properties ./
COPY gradle gradle
RUN chmod +x ./gradlew
RUN --mount=type=cache,target=/root/.gradle ./gradlew --no-daemon help
COPY src src
RUN --mount=type=cache,target=/root/.gradle ./gradlew --no-daemon bootJar

FROM eclipse-temurin:25-jre

ARG IMAGE_TAG=local
LABEL org.opencontainers.image.version=$IMAGE_TAG

WORKDIR /app
RUN mkdir -p /data/uploads/products
COPY --from=build /workspace/build/libs/*.jar /app/campus-trade-backend.jar

ENV SERVER_PORT=8080
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/campus-trade-backend.jar"]
