FROM eclipse-temurin:17-jdk AS builder

WORKDIR /workspace
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn
RUN ./mvnw dependency:go-offline -q

COPY backend/src ./backend/src
RUN ./mvnw package -DskipTests -q

FROM eclipse-temurin:17-jre

WORKDIR /app
COPY --from=builder /workspace/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]