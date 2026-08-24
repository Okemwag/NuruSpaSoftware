FROM eclipse-temurin:24-jdk-alpine AS build

WORKDIR /workspace

COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN ./mvnw -B -q -DskipTests dependency:go-offline

COPY src src
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:24-jre-alpine AS runtime

RUN addgroup -S nuru && adduser -S nuru -G nuru

WORKDIR /app

COPY --from=build /workspace/target/*.jar /app/nuru.jar

USER nuru

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-Djava.security.egd=file:/dev/./urandom", "-jar", "/app/nuru.jar"]
