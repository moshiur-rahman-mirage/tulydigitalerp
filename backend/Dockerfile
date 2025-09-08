FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY build/libs/TuliDigital.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.config.location=file:/app/config/application.properties"]