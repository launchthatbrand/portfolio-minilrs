FROM node:22-alpine AS frontend
WORKDIR /app/frontend
RUN corepack enable
ENV CI=true
COPY frontend/ ./
RUN pnpm install && pnpm build

FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /app/backend
COPY backend/pom.xml ./
RUN mvn dependency:go-offline -q
COPY backend/src ./src
COPY --from=frontend /app/frontend/dist ../frontend/dist
RUN mvn clean package -DskipTests -Dskip.frontend.build=true -q

FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app
COPY --from=backend /app/backend/target/minilrs-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
