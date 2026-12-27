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

- **Dashboard** com estatísticas em tempo real: total, disponíveis, ocupadas, taxa de ocupação e totais por tipo (`GET /api/parking/stats`)
- **Listagem completa de vagas** com filtros por disponibilidade e tipo (`GET /api/parking?available=&type=`)
- **Criar vaga** com número e tipo — carro, moto ou acessível (`POST /api/parking`)
- **Reservar vaga** com placa opcional do veículo, validada no domínio (formato antigo `ABC1234` ou Mercosul `ABC1D23`) (`POST /api/parking/reserve`)
- **Liberar vaga** — devolve a vaga ao disponível e limpa placa/data (`POST /api/parking/{n}/release`)
- **Editar vaga** — renomear número e/ou trocar o tipo, com proteção contra número duplicado (`PUT /api/parking/{n}`)
- **Excluir vaga** — somente quando disponível (`DELETE /api/parking/{n}`)
- Respostas padronizadas em JSON (DTOs), inclusive para erros (400 validação, 404 inexistente, 409 conflito)
- Tratamento centralizado de exceções com `@RestControllerAdvice` (sem vazar detalhes internos)
- Reserva concorrente protegida com trava pessimista no banco
- **Dados fake de teste** via Flyway: 20 vagas (A1–D5), 3 tipos e 5 vagas ocupadas com placas brasileiras
- Frontend responsivo (mobile-first) com dashboard, filtros, cards de vagas, modais e feedback via toast
- CORS configurável via variável de ambiente
- Health check do backend (`/actuator/health`) usado pelo Docker Compose

## Arquitetura (DDD pragmático em camadas)

O backend segue uma estrutura de camadas com separação de responsabilidades, onde o **domínio não depende de framework**:

```
backend/src/main/java/com/estacionamento/
├── domain/                  # Camada de domínio (sem dependência de framework)
│   ├── model/               #   ParkingSpot (agregado com reserve()/release()), SpotType
│   ├── repository/          #   ParkingSpotRepository (porta de persistência)
│   └── exception/           #   DomainException + exceções de negócio (404/409/400)
├── application/             # Casos de uso (ParkingService, ParkingStats, @Transactional)
├── infrastructure/          # Detalhes técnicos
│   ├── persistence/         #   Spring Data JPA + adapter da porta do domínio
│   └── config/              #   WebConfig (CORS), LoggingInterceptor
└── web/                     # Interface REST
    ├── ParkingController    #   Endpoints (CRUD, reserva, liberação, stats)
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
├── features/parking-lot/           # Página principal (dashboard + filtros + cards + ações)
│   ├── spot-modal/                 #   Modal de criar/editar/reservar
│   └── confirm-modal/              #   Confirmação de exclusão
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

| Método | Caminho | Corpo | Sucesso | Erros |
|--------|---------|-------|---------|-------|
| `GET` | `/api/parking` | — | `200` lista de vagas (filtros `?available=true\|false&type=CARRO\|MOTO\|ACESSIVEL`) | — |
| `GET` | `/api/parking/stats` | — | `200` estatísticas do dashboard | — |
| `POST` | `/api/parking` | `{ "spotNumber": "E1", "type": "MOTO" }` | `201` vaga criada | `400` · `409` número duplicado |
| `POST` | `/api/parking/reserve` | `{ "spotNumber": "A1", "plate": "ABC1D23" }` | `200` vaga reservada | `400` placa inválida · `404` · `409` ocupada |
| `POST` | `/api/parking/{n}/release` | — | `200` vaga liberada | `404` · `409` não reservada |
| `PUT` | `/api/parking/{n}` | `{ "spotNumber": "A10", "type": "ACESSIVEL" }` | `200` vaga atualizada | `400` · `404` · `409` número duplicado |
| `DELETE` | `/api/parking/{n}` | — | `204` | `404` · `409` reservada |

Exemplo de vaga:

```json
{
  "id": 2,
  "spotNumber": "A2",
  "type": "CARRO",
  "available": false,
  "plate": "ABC1D23",
  "reservedAt": "2026-12-20T08:15:00"
}
```

> `plate` e `reservedAt` são omitidos quando a vaga está disponível.

Exemplo de estatísticas:

```json
{
  "total": 20,
  "available": 15,
  "reserved": 5,
  "occupancyRate": 25.0,
  "byType": {
    "CARRO": { "total": 13, "available": 8 },
    "MOTO": { "total": 4, "available": 4 },
    "ACESSIVEL": { "total": 3, "available": 3 }
  }
}
```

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
- `V2__seed_parking_spots.sql` — seed inicial das vagas (A1–B5)
- `V3__add_type_and_plate.sql` — colunas de tipo e placa do veículo
- `V4__expand_fake_data.sql` — **dados fake**: 20 vagas (A1–D5), tipos variados e 5 ocupadas com placas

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
