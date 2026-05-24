FROM openjdk:8-jdk-alpine

WORKDIR /app

COPY target/blog-service-1.0-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
