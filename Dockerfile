FROM docker.io/maven:3.9.8-eclipse-temurin-21-alpine AS build

WORKDIR /app

COPY pom.xml .

RUN mvn dependency:go-offline -B

COPY src ./src

RUN mvn clean package -DskipTests

FROM busybox:1.36.1-uclibc AS busybox

FROM docker.io/eclipse-temurin:21-jre-alpine as runtime

WORKDIR /app

ENV OPENAI_API_KEY=""

COPY --from=build /app/target/*.jar app.jar

COPY --from=busybox /bin/wget /usr/bin/wget

CMD ["java", "-jar", "app.jar"]