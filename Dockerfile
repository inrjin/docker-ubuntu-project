FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY build/libs/java-pi-monitor.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]