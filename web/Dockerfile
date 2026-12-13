FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY core core
COPY persistence persistence
COPY web web
RUN mvn -B -ntp package -pl web -am -DskipTests

FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
COPY --from=build /src/web/target/web-1.0.jar app.jar
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=55 -XX:ActiveProcessorCount=2 -XX:+UseSerialGC"
USER 10001
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
