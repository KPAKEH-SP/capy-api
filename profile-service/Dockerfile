FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /build

COPY pom.xml .
COPY security-lib/pom.xml security-lib/
COPY auth-service/pom.xml auth-service/
COPY chats-service/pom.xml chats-service/
COPY key-service/pom.xml key-service/
COPY friends-service/pom.xml friends-service/
COPY profile-service/pom.xml profile-service/

COPY security-lib/src security-lib/src
COPY profile-service/src profile-service/src

RUN mvn package -pl security-lib,friends-service -am -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /build/friends-service/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]