# Arquitetura

## Visão geral

A Campus Booking API segue uma arquitetura em camadas por domínio. Controllers cuidam do contrato HTTP e validação estrutural; services concentram regras e limites transacionais; repositories isolam a persistência. Entidades JPA não são expostas diretamente: as respostas usam DTOs imutáveis.

```mermaid
flowchart LR
    Auth["auth + security"] --> User["user"]
    Campus["campus"] --> Booking["booking"]
    User --> Booking
    Booking --> Report["report"]
    Common["common + config"] --> Auth
    Common --> Campus
    Common --> Booking
    Common --> Report
```

## Módulos

| Pacote | Responsabilidade |
|---|---|
| `auth` | cadastro público e autenticação |
| `security` | principal autenticado, emissão/leitura de JWT e respostas REST 401/403 |
| `user` | usuários, perfis e administração |
| `campus` | prédios, salas, recursos, funcionamento e manutenção |
| `booking` | disponibilidade, política de horários, ciclo da reserva e histórico |
| `report` | agregação de utilização e exportação CSV |
| `common` | exceções e contrato padronizado de erros |
| `config` | propriedades tipadas, relógio, segurança e OpenAPI |

## Modelo de dados

```mermaid
erDiagram
    BUILDINGS ||--o{ ROOMS : possui
    ROOMS }o--o{ RESOURCES : oferece
    ROOMS ||--o{ OPERATING_HOURS : funciona
    ROOMS ||--o{ MAINTENANCE_BLOCKS : bloqueia
    USERS ||--o{ RESERVATIONS : solicita
    ROOMS ||--o{ RESERVATIONS : recebe
    RESERVATIONS ||--o{ RESERVATION_EVENTS : registra
    USERS ||--o{ RESERVATION_EVENTS : executa
```

Os índices principais atendem busca de sala por capacidade/estado, conflito por sala/período/status, limite futuro por solicitante e leitura cronológica de auditoria.

## Segurança

- Senhas são armazenadas com BCrypt.
- A autenticação é stateless e usa JWT assinado por HMAC.
- O cadastro público cria apenas perfil `STUDENT`.
- Mudança de perfil/estado e cadastros estruturais exigem `ADMIN`.
- Relatórios e decisões exigem `PROFESSOR` ou `ADMIN`.
- Acesso de aluno a reservas é sempre limitado às próprias reservas.

## Consistência e concorrência

O conflito lógico é definido pela condição `novoInicio < fimExistente && novoFim > inicioExistente`. Intervalos adjacentes, por exemplo 10:00–11:00 e 11:00–12:00, são permitidos.

Na solicitação, a sala é carregada com bloqueio pessimista de escrita. A transação valida horário, manutenção, limite e sobreposição antes de persistir. Requisições concorrentes para a mesma sala ficam serializadas no banco. Na aprovação, a reserva e a sala também são bloqueadas e a existência de outra reserva aprovada é conferida novamente.

O campo `version` oferece proteção otimista adicional nas entidades mais disputadas.

## Migrações

- `V1__create_schema.sql`: tabelas, chaves, checks e índices.
- `V2__seed_demo_data.sql`: usuários, prédios, salas, recursos, horários e manutenção de demonstração.

O Hibernate usa `ddl-auto=validate`: alterações estruturais devem entrar em uma nova migração Flyway.

## Relatório de utilização

O relatório considera somente reservas aprovadas. Para cada sala ativa, soma os minutos aprovados que intersectam o período e divide pelos minutos de funcionamento configurados. O mesmo resultado é exposto em JSON e CSV UTF-8.
