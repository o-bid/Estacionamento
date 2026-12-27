# Contribuindo com o Estacionamento

Obrigado por interesse em contribuir! Este documento explica como preparar o ambiente, rodar o projeto, testar suas mudanças e abrir um pull request.

## Pré-requisitos

- **JDK 17** (recomendado: Eclipse Temurin)
- **Node.js 22.22+ ou 24**
- **Docker** (com Docker Compose, para subir o MySQL)
- **Maven** não é obrigatório: o projeto usa o wrapper (`./mvnw`)

## Como rodar o projeto

### Backend (Spring Boot)

Na raiz do repositório:

```bash
./mvnw -pl backend spring-boot:run
```

> No Windows, use `mvnw.cmd -pl backend spring-boot:run` no Prompt de Comando, ou `.\mvnw -pl backend spring-boot:run` no PowerShell.

Antes de rodar a aplicação, suba apenas o banco de dados com o Docker Compose:

```bash
docker compose up -d db
```

Copie `.env.example` para `.env` e ajuste os valores conforme necessário (nunca versione o `.env` real).

### Frontend (Angular)

```bash
cd frontend/src
npm install
npm start
```

A aplicação ficará disponível em `http://localhost:4200` por padrão.

## Como rodar os testes

### Backend

```bash
./mvnw verify
```

Esse comando compila, roda os testes unitários/integração e gera o relatório do JaCoCo.

### Frontend

```bash
cd frontend/src
npm test
```

> Em ambiente de CI o teste roda em modo headless (`CI=true`).

## Fluxo de branch

1. Atualize a `master` antes de começar:

   ```bash
   git checkout master
   git pull origin master
   ```

2. Crie uma branch a partir de `master` usando os prefixos:
   - `feature/*` — novas funcionalidades
   - `fix/*` — correções de bug
   - `docs/*` — alterações de documentação

   Exemplo:

   ```bash
   git checkout -b feature/filtro-por-placa
   ```

3. Faça suas alterações, commite e abra o pull request para `master`.

## Padrão de commit

Utilizamos [Conventional Commits](https://www.conventionalcommits.org/). Formato:

```
<tipo>: <descrição curta em imperativo>
```

Exemplos:

- `feat: adiciona filtro por placa na listagem de veículos`
- `fix: corrige cálculo de valor da estadia ao ultrapassar 24 horas`
- `refactor: extrai serviço de cálculo de tarifas`
- `docs: atualiza instruções de execução no README`
- `test: cobre cenário de entrada duplicada de placa`
- `chore: configura workflow de CI`

## Fluxo de pull request

1. Abra o PR para a branch `master` com um título claro e a descrição preenchida no template.
2. Certifique-se de que os testes passam localmente (`./mvnw verify` e `npm test`).
3. Aguarde a revisão e responda aos comentários.
4. Após aprovação, o merge é feito em **squash merge**, mantendo o histórico limpo.

## Como reportar bugs

- Abra uma issue usando o template **Relatório de Bug** e siga os campos: descrição, passos para reproduzir, comportamento esperado, ambiente e prints/logs.
- Para **vulnerabilidades de segurança**, não abra uma issue pública — siga o processo descrito em [`SECURITY.md`](SECURITY.md).

## Licença

Ao contribuir, você concorda que suas contribuições serão licenciadas sob a [MIT License](LICENSE).
