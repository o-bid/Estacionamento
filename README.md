# Sistema de Estacionamento

Aplicação em desenvolvimento para gerenciamento de vagas de estacionamento. O repositório contém uma API backend em Java com Spring Boot e uma interface frontend iniciada com Angular.

> **Status:** projeto em desenvolvimento. A estrutura atual ainda precisa de ajustes para que backend e frontend possam ser compilados e executados de ponta a ponta. Consulte a seção [Pendências conhecidas](#pendências-conhecidas) antes de iniciar.

## Tecnologias identificadas

- **Backend:** Java, Spring Boot, Spring Web, Spring Data JPA, Hibernate e Lombok (utilizado no código).
- **Persistência:** MySQL.
- **Frontend:** Angular e TypeScript.
- **Comunicação:** API REST com JSON.

## Funcionalidades presentes no código

- Consulta de vagas disponíveis.
- Reserva de uma vaga informando seu número.
- Verificação de vaga inexistente ou já ocupada.
- Registro do estado de disponibilidade da vaga.

Essas funcionalidades estão representadas principalmente em `ParkingController`, `ParkingService`, `ParkingSpot` e `ReserveSpotComponent`. A integração completa ainda depende dos ajustes listados abaixo.

## Estrutura atual do repositório

```text
Estacionamento/
├── backend/
│   └── src/
│       ├── main/
│       │   ├── java/com/estacionamento/estacionamento/
│       │   │   ├── config/
│       │   │   ├── controller/
│       │   │   ├── model/
│       │   │   ├── repository/
│       │   │   └── service/
│       │   └── resources/application.properties
│       └── test/
└── frontend/
    └── src/
        ├── app/
        │   └── reserve-spot/
        ├── angular.json
        ├── main.ts
        ├── index.html
        ├── package.json
        └── styles.css
```

## Pré-requisitos

Para preparar o ambiente de desenvolvimento, serão necessários:

- JDK compatível com a versão do Spring Boot que for definida no projeto.
- MySQL Server.
- Node.js e npm em versões compatíveis com a versão do Angular CLI escolhida.
- Angular CLI, após a configuração correta das dependências do frontend.

As versões exatas ainda não estão documentadas no projeto. Defina e registre essas versões antes de configurar CI/CD ou publicar a aplicação.

## Configuração do banco de dados

O arquivo de configuração atual está em:

`backend/src/main/resources/application.properties`

Ele aponta para um banco MySQL chamado `estacionamento`, na porta `3307`, com usuário configurado localmente. Crie o banco e ajuste a URL, o usuário e a senha conforme seu ambiente.

**Segurança:** não mantenha credenciais reais no Git. Use variáveis de ambiente ou um arquivo de configuração local fora do versionamento. Se alguma senha real já foi enviada ao GitHub, altere-a e remova-a do histórico conforme necessário.

Exemplo de configuração por variáveis de ambiente (adapte o `application.properties` para lê-las):

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3307/estacionamento?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

## Executar o projeto

### Backend

O ZIP analisado não contém `pom.xml` nem `build.gradle`. Portanto, ainda não há como fornecer um comando de inicialização reproduzível para o backend. Inclua o arquivo de build Maven ou Gradle, declare as dependências utilizadas e então documente aqui o comando de execução.

### Frontend

O workspace Angular está atualmente dentro de `frontend/src/`. O `package.json` incluído nesse diretório contém apenas uma dependência chamada `angular` e não declara o conjunto de pacotes do Angular Framework/CLI. Assim, os comandos abaixo só funcionarão depois de corrigir o manifesto e instalar as dependências oficiais compatíveis:

```bash
cd frontend/src
npm install
npx ng serve
```

Quando configurado, o servidor de desenvolvimento do Angular normalmente fica disponível em `http://localhost:4200/`.

## Endpoints representados no backend

O controller contém operações para:

| Método | Caminho pretendido | Descrição |
|---|---|---|
| `GET` | `/api/parking` | Consultar vagas disponíveis |
| `POST` | `/api/parking/reserve` | Reservar uma vaga |

O caminho base anotado no controller e alguns imports/trechos do código precisam ser corrigidos antes de considerar esses endpoints funcionais. Confirme o caminho efetivo após os ajustes e atualize esta tabela.

Exemplo de corpo JSON esperado pela operação de reserva:

```json
{
  "spotNumber": "A1"
}
```

## Pendências conhecidas

Com base nos arquivos presentes nesta versão do projeto:

1. **Build do backend:** não foi encontrado `pom.xml` nem `build.gradle` no ZIP.
2. **Pacotes Java:** há declarações `package` e imports inconsistentes entre classes do pacote `com.estacionamento.estacionamento` e `com.estacionamento`.
3. **Controller:** o mapeamento base aparece como `/api;parking`; revisar para `/api/parking` se esse for o caminho desejado.
4. **Controller:** há um erro de digitação em `Excption` e faltam imports para algumas classes utilizadas.
5. **Service/model:** revisar imports, tipos e propriedades; por exemplo, o service usa `reservedAt`, mas esse campo não aparece no model apresentado.
6. **Banco:** `spring.jpa.hibernate.ddl-auto=create-drop` apaga e recria as tabelas ao iniciar a aplicação. É inadequado para dados persistentes; use uma estratégia apropriada ao ambiente e migrações para produção.
7. **Credenciais:** a configuração atual contém usuário e senha diretamente no arquivo. Remova segredos do código versionado.
8. **Frontend:** `package.json` não declara `@angular/core`, `@angular/common`, `@angular/router`, `@angular/forms`, `@angular/platform-browser` nem `@angular/cli`, embora o código importe módulos do Angular.
9. **Rotas Angular:** `app.routes.ts` está vazio e o componente de reserva ainda precisa ser conectado à aplicação.
10. **Integração HTTP:** configurar `provideHttpClient()` no bootstrap/configuração do Angular e definir a URL da API ou um proxy de desenvolvimento.
11. **CORS e API:** restringir as origens permitidas em vez de liberar `*` quando a aplicação for publicada.
12. **Testes:** ampliar os testes unitários e de integração para reserva, vaga indisponível e vaga inexistente.

## Próximos passos sugeridos

- Corrigir a estrutura do repositório para que `backend/` e `frontend/` sejam diretórios versionados pelo mesmo repositório Git, caso essa seja a arquitetura desejada.
- Completar o build Maven/Gradle e padronizar os pacotes Java.
- Corrigir o mapeamento REST e validar os endpoints.
- Corrigir as dependências do Angular, configurar o cliente HTTP e ligar o componente às rotas.
- Externalizar credenciais e substituir `create-drop` por uma estratégia segura de persistência.
- Executar testes e documentar as versões efetivamente utilizadas.

## Contribuição

1. Crie uma branch para sua alteração.
2. Faça alterações pequenas e documentadas.
3. Execute os testes disponíveis.
4. Abra um Pull Request descrevendo o que foi alterado e como validar.

## Licença

Nenhuma licença foi identificada nos arquivos analisados. Defina uma licença antes de permitir reutilização ou distribuição do projeto.
