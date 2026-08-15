# Regras de negócio

## Perfis

| Ação | Aluno | Professor | Administrador |
|---|:---:|:---:|:---:|
| Consultar catálogo e disponibilidade | sim | sim | sim |
| Solicitar reserva | sim | não | não |
| Ver as próprias reservas | sim | sim | sim |
| Ver todas as reservas | não | sim | sim |
| Aprovar ou rejeitar | não | sim | sim |
| Cancelar reserva de outra pessoa | não | não | sim |
| Emitir relatório | não | sim | sim |
| Gerenciar usuários e catálogo | não | não | sim |

Regra de aprovação: qualquer professor ativo ou administrador ativo pode aprovar/rejeitar uma solicitação pendente. A API não modela vínculo do professor com um prédio específico.

## Estados

```mermaid
stateDiagram-v2
    [*] --> PENDING: solicitar
    PENDING --> APPROVED: professor/admin aprova
    PENDING --> REJECTED: professor/admin rejeita
    PENDING --> CANCELLED: solicitante/admin cancela
    APPROVED --> CANCELLED: solicitante/admin cancela
```

Transições fora desse fluxo retornam `INVALID_RESERVATION_STATUS`.

## Validações de período

- Reserva no passado: `RESERVATION_IN_PAST`.
- Início igual ou posterior ao fim: `INVALID_INTERVAL`.
- Duração inferior a 30 minutos: `INTERVAL_TOO_SHORT`.
- Duração superior a 12 horas: `INTERVAL_TOO_LONG`.
- Início e fim em dias diferentes: `CROSS_DAY_RESERVATION`.
- Antecedência superior ao limite configurado: `TOO_FAR_AHEAD`.
- Sala fechada no dia: `ROOM_CLOSED`.
- Fora do funcionamento: `OUTSIDE_OPERATING_HOURS`.
- Interseção com manutenção: `MAINTENANCE_CONFLICT`.
- Interseção com solicitação pendente ou reserva aprovada: `ROOM_TIME_CONFLICT` (HTTP 409).
- Limite individual de reservas futuras atingido: `FUTURE_LIMIT_REACHED`.

As buscas de disponibilidade aplicam as mesmas regras e omitem salas que não possam receber o intervalo.

## Auditoria

Criação, aprovação, rejeição e cancelamento geram um evento imutável com reserva, ator, ação, motivo e instante. O histórico é devolvido em ordem cronológica.

## Configurações

- `MAX_FUTURE_RESERVATIONS`: quantidade máxima de reservas `PENDING` ou `APPROVED` com início futuro por solicitante.
- `MAX_DAYS_AHEAD`: quantidade máxima de dias de antecedência.
- `JWT_EXPIRATION_MINUTES`: validade da sessão stateless.
