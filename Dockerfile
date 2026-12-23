# Build the JAR first: .\mvnw package -DskipTests
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system app && chown app /app
COPY target/AffiliateLinkApplication-0.0.1-SNAPSHOT.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-Xmx512m", "-jar", "app.jar"]
