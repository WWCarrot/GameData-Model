FROM node:22-alpine AS frontend-build

WORKDIR /workspace/frontend
COPY frontend/package*.json ./
RUN npm ci --cache /workspace/.cache/npm
COPY frontend ./
RUN npm run build

FROM maven:3-eclipse-temurin-21-alpine AS build

WORKDIR /workspace
COPY .mvn ./.mvn
COPY pom.xml ./
RUN mvn -B -DskipTests dependency:go-offline

COPY src ./src
COPY backend/data ./backend/data
COPY --from=frontend-build /workspace/target/classes/static ./src/main/resources/static
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S gameinsight && adduser -S gameinsight -G gameinsight
WORKDIR /app
COPY --from=build /workspace/target/game-insight-0.1.0-SNAPSHOT.jar ./app.jar

USER gameinsight
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
