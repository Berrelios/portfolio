FROM node:22-bookworm AS frontend
WORKDIR /app
COPY ecole/frontend/package.json ecole/frontend/package-lock.json ./
RUN npm ci
COPY ecole/frontend/ .
RUN npx ng build --configuration=production

FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /app
COPY ecole/backend/pom.xml .
COPY ecole/backend/src ./src
COPY --from=frontend /app/dist/frontend/browser ./frontend-dist
RUN mkdir -p src/main/resources/static \
    && cp -r frontend-dist/. src/main/resources/static/ \
    && mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=backend /app/target/gestion-ecole-0.1.0.jar app.jar
ENV SPRING_PROFILES_ACTIVE=demo
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
