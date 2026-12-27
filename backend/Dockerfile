# --- Etapa de build ---
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /workspace

# Cache de dependências: baixa antes de copiar o código
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package -q

# --- Etapa de execução ---
FROM eclipse-temurin:17-jre

WORKDIR /app

# curl é usado pelo healthcheck do Docker Compose
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

COPY --from=builder /workspace/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
