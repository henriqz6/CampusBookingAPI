FROM maven:3.9.11-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B clean package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S campus && adduser -S campus -G campus
COPY --from=build /app/target/campus-booking-api-1.0.0.jar app.jar
USER campus
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=3s --start-period=35s --retries=5 CMD wget -qO- http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
