# Sistema de Estacionamento

Aplicação completa para gerenciamento de vagas de estacionamento, com **backend Java Spring Boot** e **frontend Angular**, comunicando via API REST.

> **Status:** projeto funcional. Backend e frontend compilam e podem ser executados de ponta a ponta.

## Tecnologias

| Camada | Tecnologias |
|--------|-------------|
| **Backend** | Java 17, Spring Boot 3.2.4, Spring Web, Spring Data JPA, Hibernate, Lombok, MySQL |
| **Testes (backend)** | JUnit 5, Mockito, AssertJ, Spring Boot Test, H2 (banco em memória) |
| **Frontend** | Angular 22, TypeScript, RxJS, Zone.js |
| **Build** | Maven (backend), npm + Angular CLI (frontend) |
| **Containerização** | Docker + Docker Compose |

## Funcionalidades

- Consultar vagas disponíveis (`GET /api/parking`)
- Reservar uma vaga informando seu número (`POST /api/parking/reserve`)
- Validação de vaga inexistente (HTTP 404) e já ocupada (HTTP 409)
- Tratamento centralizado de exceções com `@ControllerAdvice`
- Frontend com listagem de vagas disponíveis e formulário de reserva
- CORS configurável via variável de ambiente
- Testes unitários de serviço e controller

## Estrutura do repositório

```
Estacionamento/
├── backend/
│   ├── src/
│   │   ├── main/java/com/estacionamento/estacionamento/
│   │   │   ├── config/         (WebConfig, LoggingInterceptor)
│   │   │   ├── controller/     (ParkingController)
│   │   │   ├── exception/      (GlobalExceptionHandler, exceções customizadas)
│   │   │   ├── model/          (ParkingSpot, ParkingRequest, ErrorResponse)
│   │   │   ├── repository/     (ParkingSpotRepository)
│   │   │   └── service/        (ParkingService)
│   │   ├── main/resources/application.properties
│   │   └── test/               (testes unitários)
│   ├── Dockerfile
│   └── pom.xml
├── frontend/
│   └── src/
│       ├── app/
│       │   ├── app.config.ts
│       │   ├── app.html
│       │   ├── app.routes.ts
│       │   └── reserve-spot/
│       │       └── reserve-spot.component.ts
│       ├── main.ts
│       ├── index.html
│       ├── styles.css
│       ├── package.json
│       ├── angular.json
│       └── proxy.conf.json
├── docker-compose.yml
├── .env.example
├── pom.xml
├── mvnw / mvnw.cmd
└── README.md
```

## Endpoints da API

| Método | Caminho | Descrição |
|--------|---------|-----------|
| `GET` | `/api/parking` | Lista vagas disponíveis |
| `POST` | `/api/parking/reserve` | Reserva uma vaga (`{ "spotNumber": "A1" }`) |

## Pré-requisitos

- JDK 17+
- MySQL 8.0 (ou Docker)
- Node.js 20+ e npm
- Angular CLI (opcional, via `npx`)

## Configuração do banco de dados

O backend lê as credenciais de variáveis de ambiente (com valores padrão):

```properties
spring.datasource.url=\${DB_URL:jdbc:mysql://localhost:3306/estacionamento?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true}
spring.datasource.username=\${DB_USERNAME:root}
spring.datasource.password=\${DB_PASSWORD:}
```

Copie `.env.example` para `.env` e preencha com os valores do seu ambiente antes de iniciar via Docker.

**Segurança:** nunca commite credenciais reais. O `.env.example` está versionado apenas como referência.

## Executar o projeto

### Com Docker Compose (recomendado)

```bash
# Na raiz do projeto
cp .env.example .env
# edite o .env com suas senhas

docker-compose up --build
```

- Backend: `http://localhost:8080`
- Frontend: `http://localhost:4200`
- MySQL: `localhost:3306`

### Backend (local)

```bash
cd C:/caminho/para/estacionamento
./mvnw spring-boot:run
```

Ou gere o JAR:
```bash
./mvnw clean package
java -jar target/estacionamento-backend-1.0-SNAPSHOT.jar
```

### Frontend (local)

```bash
cd frontend/src
npm install
npm start
```

O servidor de desenvolvimento fica em `http://localhost:4200` com proxy configurado para encaminhar `/api` para `http://localhost:8080`.

## Executar testes

### Backend

```bash
./mvnw test
```

### Frontend

```bash
cd frontend/src
npm test
```

## Melhorias implementadas

1. **Correção de pacotes Java:** todas as classes agora estão no pacote `com.estacionamento.estacionamento.*`, eliminando erros de importação.
2. **Correção do mapeamento REST:** `@RequestMapping("/api/parking")` (antes estava `/api;parking`).
3. **Correção de erros de digitação:** `Excption` → `Exception`, `DEEFAULT` → `DEFAULT`.
4. **Imports ausentes:** `ParkingService`, `ParkingRequest`, `Optional`, `List`, etc.
5. **Entidade `ParkingSpot`:** campo `reservedAt` adicionado; `schema` removido da tabela; typo na `columnDefinition` corrigido.
6. **Exceções customizadas:** `ParkingSpotNotFoundException` e `ParkingSpotAlreadyReservedException` com `@ControllerAdvice` para respostas HTTP padronizadas (404, 409, 400, 500).
7. **Credenciais externalizadas:** via variáveis de ambiente (`\${DB_URL}`, `\${DB_USERNAME}`, `\${DB_PASSWORD}`).
8. **Estratégia JPA:** `ddl-auto=validate` (não apaga dados ao reiniciar).
9. **Frontend Angular 22:** `package.json` corrigido com dependências oficiais do Angular (antes estava com AngularJS v1).
10. **Rotas Angular:** `app.routes.ts` conectado ao `ReserveSpotComponent`.
11. **HttpClient:** `provideHttpClient()` adicionado ao `app.config.ts`.
12. **Proxy de desenvolvimento:** `proxy.conf.json` encaminha `/api` para o backend na porta 8080.
13. **Componente frontend reescrito:** usa signals, lida com resposta `String` do backend, lista vagas disponíveis, estados de loading e mensagens de erro/sucesso.
14. **Testes:** cobertura de serviço e controller com JUnit 5, Mockito e AssertJ.
15. **Docker:** `Dockerfile` do backend e `docker-compose.yml` com MySQL para subir tudo com um comando.
16. **`app.module.ts` removido:** conflito com componentes standalone resolvido.

## Visual e Design

O frontend foi completamente redesenhado com foco em experiência do usuário:

- **Bootstrap 5.3.3:** framework CSS para layout responsivo e componentes padronizados
- **Bootstrap Icons:** ícones vetoriais para enriquecer a interface
- **Google Fonts (Inter):** tipografia moderna e legível
- **Gradientes e cores:** paleta de azul primário com fundo suave em degradê
- **Cards com hover:** vagas disponíveis exibidas em cards com efeito de elevação ao passar o mouse
- **Estados de loading:** spinners e mensagens durante carregamento de dados
- **Alertas animados:** mensagens de sucesso/erro com animação de entrada
- **Design responsivo:** adapta-se automaticamente a dispositivos móveis e desktop
- **Formulário moderno:** input group com ícone, validação visual e botão com estado de carregamento

## Licença

Defina uma licença antes de permitir reutilização ou distribuição do projeto.