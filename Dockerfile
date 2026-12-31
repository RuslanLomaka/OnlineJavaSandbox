# Production image, built on the server by `docker compose up -d --build`
# (compose.yaml: `build: .`). Two stages: Maven builds the jar, then a JRE
# image runs it. Base images are pinned by digest so every deploy builds from
# the same bytes; Renovate proposes digest updates.

FROM maven:3.9-eclipse-temurin-21@sha256:99e61abcff91a9b1333463bd8451fb18495d6eba9250ac66a338b518f8278320 AS build

WORKDIR /app

# Dependencies first, so this layer stays cached until pom.xml changes.
COPY pom.xml .
RUN mvn dependency:go-offline

COPY src src
# Tests already ran in CI before the deploy job started.
RUN mvn clean package -DskipTests

FROM eclipse-temurin:25-jre@sha256:daac5882d913911e9e6a8636545b89fa774963a97a2f18f57825d288246ff15a

WORKDIR /app

# The docker CLI only: the app starts runner containers through the host's
# Docker daemon via the docker.sock that compose.yaml mounts.
RUN apt-get update \
    && apt-get install -y docker.io \
    && rm -rf /var/lib/apt/lists/*

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
