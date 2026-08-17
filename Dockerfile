FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/Food-Ordering-Application-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 9090
ENTRYPOINT ["java", "-jar", "app.jar"]
