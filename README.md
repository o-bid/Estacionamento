# Sistema de Estacionamento

Aplicação completa para gerenciamento de vagas de estacionamento, com **backend Java Spring Boot** e **frontend Angular**, comunicando via API REST.

> **Status:** projeto funcional. Backend e frontend compilam, têm testes automatizados e podem ser executados de ponta a ponta via Docker Compose.

## Tecnologias

| Camada | Tecnologias |
|--------|-------------|
| **Backend** | Java 17, Spring Boot 3.2.4, Spring Web, Spring Data JPA, Hibernate, Lombok, MySQL 8 |
| **Banco de dados** | Flyway (migrations + seed), Hibernate `ddl-auto=validate` |
| **Testes (backend)** | JUnit 5, Mockito, AssertJ, MockMvc, H2 (modo MySQL), JaCoCo (cobertura) |
| **Frontend** | Angular 22, TypeScript, RxJS, Signals, Bootstrap 5, Vitest |
| **Build** | Maven (multi-módulo), npm + Angular CLI |
| **Containerização** | Docker + Docker Compose (MySQL, backend, frontend/nginx) |
| **CI/CD** | GitHub Actions, Dependabot |

## Funcionalidades

- Consultar vagas disponíveis (`GET /api/parking`)
- Reservar uma vaga informando seu número (`POST /api/parking/reserve`)
- Resposta padronizada em JSON (DTOs), inclusive para erros
- Validação de vaga inexistente (HTTP 404), já ocupada (HTTP 409) e payload inválido (HTTP 400)
- Tratamento centralizado de exceções com `@RestControllerAdvice` (sem vazar detalhes internos)
- Reserva concorrente protegida com trava pessimista no banco
- Seed automático das vagas (A1–A5, B1–B5) via Flyway
- Frontend com listagem de vagas, formulário de reserva e estados de loading/erro/sucesso
- CORS configurável via variável de ambiente
- Health check do backend (`/actuator/health`) usado pelo Docker Compose

## Arquitetura (DDD pragmático em camadas)

O backend segue uma estrutura de camadas com separação de responsabilidades, onde o **domínio não depende de framework**:

```
backend/src/main/java/com/estacionamento/
├── domain/                  # Camada de domínio (sem dependência de framework)
│   ├── model/               #   ParkingSpot (agregado com regra de negócio em reserve())
│   ├── repository/          #   ParkingSpotRepository (porta de persistência)
│   └── exception/           #   DomainException, ParkingSpotNotFoundException, ...
├── application/             # Casos de uso (ParkingService, @Transactional)
├── infrastructure/          # Detalhes técnicos
│   ├── persistence/         #   Spring Data JPA + adapter da porta do domínio
│   └── config/              #   WebConfig (CORS), LoggingInterceptor
└── web/                     # Interface REST
    ├── ParkingController    #   Endpoints
    ├── dto/                 #   Records de request/response (não expõe entidades)
    └── handler/             #   GlobalExceptionHandler
```

**Fluxo de uma reserva:**

```
Controller (DTO) → ParkingService (caso de uso, transação)
    → ParkingSpotRepository (porta) → ParkingSpotRepositoryAdapter (adapter)
        → ParkingSpotJpaRepository (Spring Data, SELECT ... FOR UPDATE)
    → ParkingSpot.reserve()  ← regra de negócio no domínio
```

### Frontend

```
frontend/src/app/
├── core/
│   ├── models/parking.model.ts     # Interfaces tipadas da API
│   └── services/parking.service.ts # Camada de acesso à API (HttpClient)
├── reserve-spot/                   # Componente da reserva (template/estilos separados)
├── app.routes.ts / app.config.ts   # Roteamento e providers
```

## Estrutura do repositório

```
Estacionamento/
├── backend/
│   ├── src/main/java/com/estacionamento/   # Código (camadas domain/application/infra/web)
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── db/migration/                   # Flyway: V1 schema, V2 seed
│   ├── src/test/                           # Testes unitários e de integração
│   ├── Dockerfile
│   └── pom.xml                             # Módulo Maven
├── frontend/
│   ├── src/                                # Projeto Angular (package.json, angular.json, app/)
│   ├── Dockerfile                          # Build (node) + nginx
│   ├── nginx.conf                          # Proxy /api → backend
│   └── .dockerignore
├── .github/
│   ├── workflows/ci.yml                    # CI: build + testes (backend e frontend)
│   ├── ISSUE_TEMPLATE/                     # Templates de issue
│   ├── PULL_REQUEST_TEMPLATE.md
│   └── dependabot.yml
├── docker-compose.yml                      # MySQL + backend + frontend
├── pom.xml                                 # Pai/agregador Maven
├── .env.example                            # Variáveis de ambiente de exemplo
├── CONTRIBUTING.md / SECURITY.md / LICENSE
├── mvnw / mvnw.cmd / .mvn/
└── README.md
```

## Endpoints da API

| Método | Caminho | Corpo | Sucesso (200) | Erros |
|--------|---------|-------|---------------|-------|
| `GET` | `/api/parking` | — | `[{ "id": 1, "spotNumber": "A1", "available": true, "reservedAt": null }]` | — |
| `POST` | `/api/parking/reserve` | `{ "spotNumber": "A1" }` | `{ "message": "Vaga A1 reservada com sucesso!" }` | `400` validação · `404` inexistente · `409` ocupada |

Formato de erro (padrão):

```json
{ "status": 409, "message": "Essa vaga já está reservada!" }
```

Com detalhes de validação:

```json
{ "status": 400, "message": "Erro de validação", "errors": { "spotNumber": "..." } }
```

## Pré-requisitos

- JDK 17+
- Node.js 22.22+ ou 24+ e npm
- Docker + Docker Compose (opcional, para executar tudo de uma vez)

## Configuração do banco de dados

O backend lê as credenciais de variáveis de ambiente (com valores padrão):

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/estacionamento?...}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
app.cors.allowed-origins=${APP_CORS_ALLOWED_ORIGINS:http://localhost:4200}
```

Copie `.env.example` para `.env` e preencha com os valores do seu ambiente antes de iniciar via Docker.

**Segurança:** nunca commite credenciais reais. O `.env.example` está versionado apenas como referência.

O schema é gerenciado pelo **Flyway** (`backend/src/main/resources/db/migration/`):

- `V1__create_parking_spots.sql` — criação da tabela
- `V2__seed_parking_spots.sql` — seed das vagas padrão

## Executar o projeto

### Com Docker Compose (recomendado)

```bash
# Na raiz do projeto
cp .env.example .env
# edite o .env com suas senhas

docker compose up --build
```

- Frontend: `http://localhost:4201`
- Backend: `http://localhost:8080` (health: `http://localhost:8080/actuator/health`)
- MySQL: `localhost:3306`

> **Nota:** o frontend no Compose usa a porta **4201** para não conflitar com outros serviços que já ocupam a 4200. Ajuste `ports` em `docker-compose.yml` se preferir.

### Backend (local)

```bash
# Compilar e testar (raiz do repositório)
./mvnw verify

# Executar (o banco MySQL precisa estar acessível)
./mvnw -pl backend spring-boot:run
```

Ou gere o JAR:

```bash
./mvnw -pl backend -DskipTests package
java -jar backend/target/estacionamento-backend-1.0-SNAPSHOT.jar
```

### Frontend (local)

```bash
cd frontend/src
npm install
npm start
```

O servidor de desenvolvimento fica em `http://localhost:4200` com proxy configurado (`proxy.conf.json`) para encaminhar `/api` para `http://localhost:8080`.

## Executar testes

### Backend (unitários + integração + cobertura)

```bash
./mvnw verify
```

Relatório de cobertura: `backend/target/site/jacoco/index.html`

### Frontend

```bash
cd frontend/src
npm test
```

## Integração contínua

O workflow `.github/workflows/ci.yml` roda em cada push/PR:

- **backend:** `./mvnw verify` (compila, testa e gera cobertura com JaCoCo) em JDK 17
- **frontend:** `npm ci`, `npm run build` e `npm test` em Node 24

O Dependabot (`.github/dependabot.yml`) abre PRs semanais para atualizar dependências Maven, npm e actions.

## Contribuindo

Veja [CONTRIBUTING.md](CONTRIBUTING.md) para fluxo de branches, padrão de commits (Conventional Commits) e abertura de PRs.

## Licença

Distribuído sob a licença [MIT](LICENSE).
