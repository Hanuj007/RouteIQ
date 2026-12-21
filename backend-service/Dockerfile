FROM ubuntu:latest
LABEL authors="hanujtrivedi"
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]