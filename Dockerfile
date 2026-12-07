FROM docker.axoniq.io/axoniq/axonserver:2025.2.0 AS axon
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

FROM maven:3.9.12-eclipse-temurin-21 AS build
ARG MODULE
WORKDIR /project
COPY . .
RUN --mount=type=cache,id=enset-maven,target=/root/.m2,sharing=locked \
    mvn -B -ntp -pl "${MODULE}" -am package \
    && cp "${MODULE}/target/${MODULE}-0.0.1-SNAPSHOT.jar" /service.jar

FROM eclipse-temurin:21-jre
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
COPY --from=build /service.jar /service.jar
ENTRYPOINT ["java", "-jar", "/service.jar"]
