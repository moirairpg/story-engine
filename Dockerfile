FROM eclipse-temurin:25-jre-ubi10-minimal

ARG JAR_FILE

WORKDIR /opt/moirai

COPY ${JAR_FILE:?} storyengine.jar

EXPOSE 8080

CMD ["java", "-jar", "/opt/moirai/storyengine.jar"]
