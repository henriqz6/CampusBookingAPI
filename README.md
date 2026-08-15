# Campus Booking API

API REST completa para reservar salas, laboratórios, auditórios e espaços de estudo de uma universidade. O projeto reúne autenticação JWT, regras de negócio de agenda, aprovação por perfil, auditoria, relatórios e proteção contra reservas simultâneas.

## Tecnologias

- Java 21 e Spring Boot 3.5
- Maven, Spring Web, Spring Data JPA e Spring Security
- JWT com JJWT
- MySQL 8.4 e Flyway
- OpenAPI/Swagger UI com springdoc
- JUnit 5, MockMvc, H2 e testes de concorrência
- Docker Compose e GitHub Actions

## Início rápido com Docker

Pré-requisito: Docker com o plugin Compose.

```bash
docker compose up --build
```

Quando os serviços estiverem saudáveis:

- página inicial: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- especificação OpenAPI: http://localhost:8080/v3/api-docs
- saúde: http://localhost:8080/actuator/health
- MySQL no host: `localhost:3310`

As migrações criam o esquema, índices e dados de demonstração automaticamente. O seed é idempotente.

Para encerrar:

```bash
docker compose down
```

Use `docker compose down -v` somente se também quiser apagar o volume local do MySQL.

## Contas de demonstração

Todas usam a senha `Campus123!`.

| Perfil | E-mail | O que pode fazer |
|---|---|---|
| Aluno | `aluno@campus.demo` | consultar disponibilidade, solicitar e cancelar as próprias reservas |
| Professor | `professor@campus.demo` | consultar todas as reservas, aprovar/rejeitar e emitir relatórios |
| Administrador | `admin@campus.demo` | permissões de professor, cadastros e gestão de usuários |

As credenciais existem apenas para demonstração. Troque `JWT_SECRET` e remova ou altere essas contas antes de publicar o sistema.

## Executar sem Docker

Pré-requisitos: JDK 21 e MySQL 8 em execução.

```bash
cp .env.example .env
set -a
. ./.env
set +a
./mvnw spring-boot:run
```

O valor padrão de `DATABASE_URL` espera MySQL em `localhost:3310`. As variáveis disponíveis são:

| Variável | Padrão | Finalidade |
|---|---|---|
| `DATABASE_URL` | `jdbc:mysql://localhost:3310/campus_booking?...` | conexão JDBC |
| `DATABASE_USER` | `campus` | usuário do banco |
| `DATABASE_PASSWORD` | `campus_password` | senha do banco |
| `JWT_SECRET` | segredo de demonstração | assinatura dos tokens; mínimo de 32 bytes |
| `JWT_EXPIRATION_MINUTES` | `120` | validade do JWT |
| `MAX_FUTURE_RESERVATIONS` | `5` | limite de reservas futuras por solicitante |
| `MAX_DAYS_AHEAD` | `120` | antecedência máxima permitida |
| `SERVER_PORT` | `8080` | porta HTTP |

## Fluxo pelo Swagger

1. Execute `POST /api/v1/auth/login` com uma conta de demonstração.
2. Copie o campo `token` da resposta.
3. Clique em **Authorize** no Swagger e informe somente o token ou `Bearer <token>`, conforme exibido pela interface.
4. Como aluno, consulte `GET /api/v1/availability` e crie uma solicitação em `POST /api/v1/reservations`.
5. Entre como professor ou administrador e use `POST /api/v1/reservations/{id}/approve`.
6. Consulte `GET /api/v1/reservations/{id}/history` e o relatório em `GET /api/v1/reports/utilization`.

O arquivo [requests.http](requests.http) contém requisições prontas para IntelliJ IDEA, VS Code com REST Client e ferramentas compatíveis.

## Exemplo com cURL

Autenticar o aluno:

```bash
curl -s http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"aluno@campus.demo","password":"Campus123!"}'
```

Consultar disponibilidade (ajuste as datas para um período futuro):

```bash
curl -G http://localhost:8080/api/v1/availability \
  -H "Authorization: Bearer $STUDENT_TOKEN" \
  --data-urlencode 'startsAt=2026-09-14T10:00:00' \
  --data-urlencode 'endsAt=2026-09-14T11:30:00' \
  --data-urlencode 'capacity=20' \
  --data-urlencode 'resource=PROJECTOR'
```

Criar uma solicitação:

```bash
curl http://localhost:8080/api/v1/reservations \
  -H "Authorization: Bearer $STUDENT_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"roomId":1,"startsAt":"2026-09-14T10:00:00","endsAt":"2026-09-14T11:30:00","purpose":"Projeto integrador"}'
```

O script `scripts/demo.sh` automatiza login, disponibilidade, solicitação, aprovação, relatório e cancelamento. Com a API ativa em Linux:

```bash
./scripts/demo.sh
```

## Endpoints principais

Todos os endpoints de negócio usam o prefixo versionado `/api/v1`.

| Grupo | Operações |
|---|---|
| Autenticação | `POST /auth/register`, `POST /auth/login` |
| Usuários | `GET /users`, `PATCH /users/{id}` (admin) |
| Prédios | listar e CRUD em `/buildings` |
| Recursos | listar e CRUD em `/resources` |
| Salas | busca paginada, detalhe e CRUD em `/rooms` |
| Agenda | horários em `/rooms/{id}/operating-hours` e manutenções em `/rooms/{id}/maintenance` |
| Disponibilidade | `GET /availability` com período, capacidade, prédio e recurso |
| Reservas | solicitar, listar, detalhar, aprovar, rejeitar, cancelar e consultar histórico |
| Relatórios | utilização por sala em JSON e CSV |

Listagens aceitam paginação e ordenação do Spring Data, por exemplo `?page=0&size=20&sort=name,asc`. A busca de salas aceita `search`, `buildingId`, `minCapacity` e `active`.

## Regras de reserva

- O início deve ser anterior ao fim, no mesmo dia e no futuro.
- A duração deve ficar entre 30 minutos e 12 horas.
- A data não pode ultrapassar `MAX_DAYS_AHEAD`.
- A sala e o prédio precisam estar ativos.
- O intervalo precisa caber no horário de funcionamento daquele dia.
- Bloqueios de manutenção impedem disponibilidade, solicitação e aprovação.
- Solicitações `PENDING` e reservas `APPROVED` bloqueiam novas solicitações no mesmo intervalo.
- O limite de reservas futuras do solicitante é configurável.
- Professor ou administrador aprova/rejeita; solicitante ou administrador cancela.
- Cada transição registra ator, ação, data e motivo.

Detalhes e decisões estão em [docs/RULES.md](docs/RULES.md).

## Concorrência

A criação bloqueia a linha da sala com `PESSIMISTIC_WRITE` dentro de uma transação. A checagem de sobreposição e a gravação acontecem enquanto esse bloqueio está ativo. Assim, duas requisições simultâneas para a mesma sala são serializadas: somente a primeira pode concluir e a segunda recebe conflito HTTP 409. A aprovação também bloqueia a reserva e a sala e repete a validação.

## Erros padronizados

Erros de autenticação, autorização, validação, conflito e regras de negócio têm status HTTP adequado e o mesmo formato:

```json
{
  "code": "ROOM_TIME_CONFLICT",
  "message": "A sala já possui uma solicitação ou reserva neste horário",
  "details": [],
  "timestamp": "2026-08-14T13:00:00Z",
  "path": "/api/v1/reservations"
}
```

## Testes e build

```bash
./mvnw test
./mvnw clean package
```

A suíte cobre regras de período, limite e permissão; registro/login; disponibilidade; solicitação/aprovação/histórico; conflito e uma disputa concorrente na qual apenas uma requisição vence.

## Arquitetura

```mermaid
flowchart TD
    Client["Swagger, cURL ou cliente REST"] --> Security["Spring Security + JWT"]
    Security --> Controllers["Controllers /api/v1"]
    Controllers --> Services["Serviços transacionais e regras"]
    Services --> Repositories["Spring Data JPA + locks"]
    Repositories --> MySQL["MySQL 8"]
    Flyway["Flyway: esquema e seed"] --> MySQL
```

Veja [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) para o desenho dos módulos e as decisões técnicas.

## Estrutura do repositório

```text
src/main/java/.../auth       cadastro e login
src/main/java/.../security   JWT e respostas 401/403
src/main/java/.../campus     prédios, salas, recursos e agenda
src/main/java/.../booking    disponibilidade, reservas e auditoria
src/main/java/.../report     relatórios JSON e CSV
src/main/resources/db        migrações Flyway
src/test                     testes unitários, integrados e concorrentes
docs                         arquitetura e regras
scripts/demo.sh              demonstração ponta a ponta
requests.http                coleção de requisições
```

## Licença

Distribuído sob a licença MIT. Consulte [LICENSE](LICENSE).
