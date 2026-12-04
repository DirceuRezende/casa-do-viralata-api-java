# user-template — Hexagonal com Java 25 + Spring Boot 4

Template de referência com um agregado `User`, autenticação JWT e observabilidade com OpenTelemetry.

```bash
docker compose up -d                                   # Postgres (5432) + Grafana LGTM (3000) + MinIO (9000)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev   # app com segredo JWT e admin de dev
./mvnw test                                             # inclui ArchitectureTest (quebra o build se a regra de dependência for violada)
```

## Banco de dados

PostgreSQL em todos os ambientes. O `docker-compose.yml` sobe o banco de desenvolvimento (`postgres:17-alpine`, a mesma imagem dos testes) com volume persistente `pgdata`. `docker compose down` para; `docker compose down -v` apaga os dados.

A conexão vem de variáveis de ambiente; os defaults apontam para o banco do compose:

| Variável | Default |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/users` |
| `DB_USERNAME` | `users` |
| `DB_PASSWORD` | `users` |

### Imagem Docker

`Dockerfile` multi-stage: **build** (JDK + Maven, cache do `~/.m2` via BuildKit) → **extract** (jar dividido nas camadas do Spring Boot) → **runtime** (só JRE, usuário sem root). As dependências (~86 MB) ficam numa camada própria; uma mudança de código gera só uma camada nova de ~100 KB para push/pull.

```bash
./mvnw test                                   # testes rodam fora do build da imagem (Testcontainers precisa de Docker)
docker build -t user-template .
docker run --rm -p 8080:8080 --network user-template_default \
  -e JWT_SECRET=<mín. 32 bytes> \
  -e DB_URL=jdbc:postgresql://postgres:5432/users \
  -e OTEL_EXPORTER_OTLP_ENDPOINT=http://lgtm:4318 \
  user-template
```

### Migrations (Flyway)

O schema é versionado pelo **Flyway** em `src/main/resources/db/migration` e aplicado automaticamente no startup. O Hibernate roda com `ddl-auto: validate`: só confere se as entidades batem com o banco, e a app não sobe se divergirem.

- Mudou uma entidade? Crie a próxima migration: `V2__descricao.sql`, `V3__...` (dois underscores).
- Nunca edite uma migration já aplicada: o Flyway detecta a mudança de checksum e recusa subir.
- Os testes de integração aplicam as mesmas migrations no Postgres do Testcontainers, então uma migration quebrada falha o `./mvnw test`.

## Endpoints

Documentação interativa (springdoc, pública em todos os profiles): **Swagger UI** em `http://localhost:8080/swagger-ui.html` e spec OpenAPI em `/v3/api-docs`. Para rotas protegidas: faça o login, clique em **Authorize** e cole o `accessToken` (sem `Bearer`).

Collection do Postman em `postman/user-template.postman_collection.json` (importe no Postman; o Login salva os tokens sozinho).

| Método | Rota | Resposta |
|---|---|---|
| GET | `/api/users?page=0&size=20` | 200 paginado (size 1..100) |
| GET | `/api/users/{id}` | 200 / 404 |
| PUT | `/api/users/{id}` | 200 / 404 (altera só o nome) |

## Estrutura

```
br.com.dirceurezende.template
├── TemplateApplication.java
└── user/                                   ← feature (bounded context)
    ├── domain/                             ← Java puro. Zero Spring/JPA/Jackson.
    │   ├── User.java                       agregado (ID gerado aqui, não no banco)
    │   ├── UserId, Email, PasswordHash     value objects (records)
    │   ├── Role.java
    │   └── DomainValidationException.java
    ├── application/                        ← casos de uso. Também sem Spring.
    │   ├── port/in/                        o que o mundo pode pedir
    │   │   ├── GetUserUseCase + UserView
    │   │   ├── ListUsersUseCase + PageResult
    │   │   ├── UpdateUserUseCase + UpdateUserCommand
    │   │   └── LoadUserCredentialsUseCase + UserCredentials   ← gancho p/ Spring Security
    │   ├── port/out/                       o que o core precisa do mundo
    │   │   ├── UserRepository
    │   │   └── PasswordHasher
    │   └── usecase/                        implementações dos use cases (POJOs)
    └── infrastructure/
        ├── adapter/in/web/                 Controller, Request/Response, ProblemDetail
        ├── adapter/out/persistence/        JpaEntity, Spring Data, Mapper, Adapter
        ├── adapter/out/security/           PasswordHasher via PasswordEncoder
        └── config/                         monta os beans + transações (TransactionTemplate)
```

### Decisões

| Decisão | Por quê |
|---|---|
| Application sem `@Service`/`@Transactional` | Casos de uso testáveis sem Spring; beans e transação montados em `UserBeansConfig`. Se preferir pragmatismo, anote o service e remova `org.springframework..` da regra do ArchUnit para `application` — decisão consciente. |
| `PasswordHash` no domínio, `PasswordHasher` como porta | Domínio nunca vê senha crua. O mesmo `PasswordEncoder` serve cadastro e login. |
| `UserView` / `UserCredentials` | O agregado não vaza para fora da application; credenciais têm porta própria para a autenticação. |
| `toString()` mascarado em Command/Request/Hash | Senha nunca vai parar em log. |
| `@NullMarked` em domain/application | Null-safety JSpecify, padrão do Spring 7. |
| Flyway + `ddl-auto: validate` | Schema versionado e revisável em SQL; o Hibernate nunca altera o banco, só valida o mapeamento. |

## Segurança (JWT + refresh token)

Rodar local: `docker compose up -d` e `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev` (segredo de dev + admin `admin@example.com` / `admin12345`, só nesse profile). Fora do dev, `JWT_SECRET` (≥ 32 bytes) é obrigatório e o primeiro admin é provisionado por fora.

| Rota | Quem |
|---|---|
| `/api/auth/login`, `/api/auth/refresh`, `/api/auth/logout` | público |
| `GET /swagger-ui.html`, `/swagger-ui/**`, `/v3/api-docs/**` | público |
| `GET /api/users` (lista) | só ADMIN |
| `GET/PUT /api/users/{id}` | ADMIN, ou o próprio usuário |

- **Login** devolve `accessToken` (JWT HS256, 15 min, `sub` = id, claim `roles`) e `refreshToken` (opaco, 7 dias, guardado só como SHA-256 em `refresh_tokens`). Use `Authorization: Bearer <accessToken>`.
- **Refresh** rotaciona: cada refresh token vale uma vez. **Logout** revoga o refresh token enviado. Usuário inativo não loga nem renova.
- Autorização por papel/dono é `@PreAuthorize` no controller; `application` segue sem Spring (os casos de uso emitem tokens pela porta `AccessTokenIssuer`).

**Limites conhecidos:** o access token continua válido até expirar (≤ 15 min) após logout; sem detecção de reuso de refresh token, sem rate limit/lockout no login e sem limpeza de refresh tokens expirados.

## Observabilidade (OpenTelemetry)

Traces, métricas e logs saem via **OTLP/HTTP** (`spring-boot-starter-opentelemetry`: Micrometer Observation + SDK OpenTelemetry). Em dev, o container `lgtm` do compose recebe tudo e mostra no **Grafana**: `http://localhost:3000` → Explore → **Tempo** (traces), **Loki** (logs), **Prometheus** (métricas).

| Sinal | O que vem automático |
|---|---|
| Traces | HTTP de entrada, Spring Security |
| Métricas | `http_server_requests_*`, JVM, pool de conexões (envio a cada 1 min) |
| Logs | Todo log do Logback, com `trace_id`/`span_id` (appender em `logback-spring.xml`); no console o traceId aparece entre colchetes |

| Variável | Default |
|---|---|
| `OTEL_EXPORTER_OTLP_ENDPOINT` | `http://localhost:4318` (traces, métricas e logs) |
| `TRACING_SAMPLING_PROBABILITY` | `1.0` (100%; reduza em produção) |

Se 3000/4317/4318 já estiverem em uso (outro LGTM rodando), suba com outras portas e aponte a app para elas:
`GRAFANA_PORT=3001 OTLP_HTTP_PORT=14318 OTLP_GRPC_PORT=14317 docker compose up -d` e `OTEL_EXPORTER_OTLP_ENDPOINT=http://localhost:14318`.

Nos testes nada é exportado (`src/test/resources/config/application.yml`).

## Testes

Unitários (fakes) rodam sem infraestrutura. Os de integração usam **Testcontainers com PostgreSQL**: precisam do Docker rodando.

## Pontos em aberto para um projeto real

- **Lock otimista**: adicionar `@Version` na entidade e versão no agregado quando houver updates concorrentes.
- **Spring Modulith**: ao surgir a segunda feature (`orders/`, `auth/`…), use `ApplicationModules.of(TemplateApplication.class).verify()` para validar fronteiras entre features.
