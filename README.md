# CampusFlow — report-service (microsserviço 08)

Microsserviço responsável pelos relatórios gerenciais do CampusFlow. Consolida a taxa de ocupação de salas e o histórico de reservas, a partir de dados que pertencem a outros microsserviços. Extraído do `ReportController` do monólito original, restrito à parte gerencial.

## Papel na arquitetura

O `report-service` é um **agregador somente leitura**: não possui banco de dados nem grava nada. Ele consulta os serviços `scheduling-service`, `space-service` e `request-service` pelo nome no Eureka, junta as respostas e calcula os indicadores. A API Gateway permanece como entrada/roteador para o Front-end Angular.

## Stack

- Java 17 + Spring Boot 3.5.16
- Spring Cloud 2025.0.3
- Eureka Client + LoadBalancer (chamadas por nome de serviço com `RestClient`)
- Spring Boot Actuator (health)
- Gradle (Kotlin DSL)
- Controller → Service → Client; DTOs na API; sem persistência

## Funcionalidades

- Calcular a taxa de ocupação por sala e por semestre (horas semanais com turma ÷ horas semanais da janela configurada).
- Informar vagas oferecidas e vagas preenchidas por sala.
- Filtrar a ocupação por tipo de espaço (`SALA`, `LABORATORIO`, `AUDITORIO`).
- Listar as solicitações do semestre com totais por status e itens já alocados.
- Filtrar o histórico de reservas por status e, opcionalmente, anexar o histórico de cada solicitação.
- Emitir um relatório gerencial consolidado com ocupação e histórico em uma única consulta.
- Responder com erro claro (`503`/`502`) quando um serviço dependente estiver indisponível.

## Endpoints (via Gateway)

| Método | Rota interna | Finalidade |
|---|---|---|
| GET | `/api/reports/room-occupancy` | Taxa de ocupação de salas |
| GET | `/api/reports/reservation-history` | Histórico de reservas |
| GET | `/api/reports/management` | Relatório consolidado |
| GET | `/actuator/health` | Saúde do serviço |

Parâmetros (todos opcionais):

| Parâmetro | Usado em | Descrição |
|---|---|---|
| `semester` | os três relatórios | Formato `2027.1`. Padrão: próximo semestre (mesma regra do monólito) |
| `spaceType` | `room-occupancy` | `SALA`, `LABORATORIO` ou `AUDITORIO` |
| `status` | `reservation-history` | `Aguardando`, `Em análise` ou `Lista de espera` |
| `includeHistory` | `reservation-history` | `true` para anexar o histórico de cada solicitação (padrão `false`) |

## Exemplos de resposta

### Taxa de ocupação

`GET /api/reports/room-occupancy?semester=2027.1`

```json
{
  "title": "Taxa de ocupação de salas",
  "generated_at": "2026-11-30T10:00:00-03:00",
  "semester": "2027.1",
  "window": "07:00–22:00, dias [1, 2, 3, 4, 5, 6]",
  "total_rooms": 1,
  "overall_occupancy_rate": 4.44,
  "rooms": [
    {
      "room_id": 40,
      "room_name": "Sala 101",
      "space_type": "SALA",
      "capacity": 40,
      "class_count": 2,
      "occupied_hours": 4.0,
      "available_hours": 90.0,
      "occupancy_rate": 4.44,
      "seats_offered": 80,
      "seats_filled": 20
    }
  ]
}
```

### Histórico de reservas

`GET /api/reports/reservation-history?semester=2027.1&status=Aguardando`

```json
{
  "title": "Histórico de reservas",
  "generated_at": "2026-11-30T10:00:00-03:00",
  "semester": "2027.1",
  "status_filter": "Aguardando",
  "total_requests": 1,
  "total_items": 2,
  "allocated_items": 0,
  "by_status": { "Aguardando": 1 },
  "requests": [ { "id": 55, "status": "Aguardando", "items": [ ] } ]
}
```

A resposta usa JSON `snake_case`, para manter compatibilidade com o Angular original do TED 1.

## Executar localmente

Pré-requisitos: JDK 17, Gradle (ou a IDE), Eureka ativo na porta 8761 e os serviços dependentes registrados.

```powershell
gradle test
gradle bootRun
```

Configurações em `src/main/resources/application.properties`:

| Propriedade | Padrão | Descrição |
|---|---|---|
| `server.port` | `8088` | Porta do serviço |
| `eureka.client.service-url.defaultZone` | `http://localhost:8761/eureka/` | Endereço do Eureka |
| `report.occupancy.open-time` | `07:00` | Início da janela semanal |
| `report.occupancy.close-time` | `22:00` | Fim da janela semanal |
| `report.occupancy.days` | `1,2,3,4,5,6` | Dias considerados (1 = segunda … 7 = domingo) |
| `report.services.*` | `scheduling-service`, `space-service`, `request-service` | Nomes dos serviços no Eureka |

Este serviço não usa banco de dados.

## Docker e Gateway

O Gateway deve rotear `/api/reports/**` para o `report-service`, e o Front-end Angular deve chamar somente o Gateway. Não publique a porta 8088 fora da rede interna. O header `Authorization` recebido é repassado aos serviços chamados; a validação do token fica a cargo do auth-service/Gateway.

## Contratos externos e observações

Este serviço espera as seguintes rotas dos serviços dependentes (JSON `snake_case`):

| Serviço | Rota | Campos usados |
|---|---|---|
| `space-service` | `GET /api/rooms` | `id`, `name`, `space_type`, `capacity`, `active` |
| `scheduling-service` | `GET /api/classes?semester=` | `room_id`, `semester`, `day_of_week`, `start_time`, `end_time`, `capacity`, `occupied` |
| `request-service` | `GET /api/requests` | `id`, `semester`, `status`, `items[].class_id` |
| `request-service` | `GET /api/requests/{id}/history` | lista de eventos (repassada como recebida) |

Se os caminhos reais dos outros serviços forem diferentes, ajuste apenas as classes do pacote `client`. A definição de "taxa de ocupação" (horas com turma ÷ horas da janela) é uma decisão deste serviço e deve ser confirmada com o professor.

## Testes

`OccupancyCalculatorTest` cobre o cálculo da taxa, o recorte pela janela semanal, dias fora da janela e salas sem turma. `ReportServiceApplicationTests` verifica a subida do contexto com o Eureka desligado. Testes de integração com os outros serviços precisam ser executados no ambiente Docker da equipe.
