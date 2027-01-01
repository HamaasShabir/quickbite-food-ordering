# QuickBite – Food Ordering System (Microservices Architecture)

A simple food ordering system built with **Java 17 + Spring Boot 3** as **3 microservices**:

| Service | Port | What it does |
|---|---|---|
| **menu-service** | 8081 | Food menu: items, prices, availability |
| **order-service** | 8082 | Place / track / cancel orders (**Event Sourcing + CQRS**) |
| **delivery-service** | 8083 | Assigns a driver, marks delivery complete |
| frontend (nginx) | 8080 | Simple web UI |

```mermaid
flowchart LR
    UI[Frontend] --> M[Menu :8081]
    UI --> O[Order :8082]
    UI --> D[Delivery :8083]
    O -->|check price| M
    O -->|assign driver| D
    D -->|delivered| O
```

---

## Syllabus topics covered (10)

| # | Syllabus topic | Unit | Where in this project |
|---|---|---|---|
| 1 | What are Microservices? | I | [docs/01-architecture.md](docs/01-architecture.md) – 3 independent services |
| 2 | SEED(S): Identifying Actors & Jobs To Be Done | I | [docs/02-seeds-actors-jtbd.md](docs/02-seeds-actors-jtbd.md) |
| 3 | Interaction Patterns with Sequence Diagrams | I | [docs/03-sequence-diagrams.md](docs/03-sequence-diagrams.md) |
| 4 | Deriving Actions and Queries from JTBDs | I | JTBD → endpoint table in docs/02; controllers split into actions/queries |
| 5 | Describing APIs as a Specification with an Open Standard | I | [api-specs/](api-specs) – OpenAPI 3.0 YAML for every service |
| 6 | Domain-Driven Design, Service Boundaries & Event Storming | II | [docs/04-boundaries-ddd-event-storming.md](docs/04-boundaries-ddd-event-storming.md) |
| 7 | Microservices Embed Their Data | II | Each service has its own H2 database – [docs/05](docs/05-data-event-sourcing-cqrs.md) |
| 8 | Event Sourcing and CQRS | II | `order-service`: `order_events` (write) + `order_view` (read), `/rebuild-read-model` |
| 9 | Containerized Environment with Docker | IV | `Dockerfile` in each service + [docker-compose.yml](docker-compose.yml) |
| 10 | Introducing a Second Microservice & Umbrella Project | IV | delivery-service hooked into order-service; root [pom.xml](pom.xml) builds all |

---

## Project structure

```
food-ordering-system/
├── pom.xml                      # Umbrella project (builds all services)
├── docker-compose.yml           # Runs everything in containers
├── menu-service/                # Spring Boot app  :8081
├── order-service/               # Spring Boot app  :8082
│   └── src/main/java/com/food/order/
│       ├── api/        controllers (commands + queries)
│       ├── command/    write side  (CQRS)
│       ├── query/      read side + projector (CQRS)
│       ├── domain/     event store (Event Sourcing)
│       └── client/     HTTP clients to menu & delivery
├── delivery-service/            # Spring Boot app  :8083
├── frontend/                    # index.html + nginx.conf
├── api-specs/                   # OpenAPI 3.0 specs
└── docs/                        # Design documents (diagrams in Mermaid)
```

---

## How to run

### Option A – Docker (easiest, only Docker needed)

```bash
docker compose up --build
```
Open **http://localhost:8080**

### Option B – Without Docker (needs Java 17+ and Maven)

On a Mac with Homebrew (`brew install openjdk@17 maven`), first point the terminal at Java 17:
```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17 PATH=/opt/homebrew/opt/openjdk@17/bin:$PATH
```

```bash
mvn clean package
```
Then start each service in its own terminal:
```bash
java -jar menu-service/target/menu-service.jar
```
```bash
java -jar delivery-service/target/delivery-service.jar
```
```bash
java -jar order-service/target/order-service.jar
```
Open `frontend/index.html` directly in the browser (it calls the services on localhost:8081-8083).

> You can also open the project in IntelliJ / VS Code and run each `*Application.java` class.

---

## Try it with curl

```bash
# 1. See the menu (query)
curl http://localhost:8081/menu

# 2. Place an order (action) – order-service checks prices with menu-service and gets a driver from delivery-service
curl -X POST http://localhost:8082/orders -H "Content-Type: application/json" \
  -d '{"customerName":"Harsh","address":"Hostel A, Room 12","items":[{"menuItemId":1,"quantity":2},{"menuItemId":7,"quantity":1}]}'

# 3. Track orders (query - read model)
curl http://localhost:8082/orders

# 4. See the event history of an order (event store)
curl http://localhost:8082/orders/ORD-XXXXXXXX/events

# 5. Driver completes delivery -> order-service gets ORDER_DELIVERED event
curl -X POST http://localhost:8083/deliveries/1/complete

# 6. Rebuild the read model only from events (Event Sourcing proof)
curl -X POST http://localhost:8082/orders/rebuild-read-model

# 7. Error case: ordering a sold-out item (id 8) -> 400
curl -X POST http://localhost:8082/orders -H "Content-Type: application/json" \
  -d '{"customerName":"Harsh","address":"Hostel A","items":[{"menuItemId":8,"quantity":1}]}'
```

## Order lifecycle (events)

```
ORDER_PLACED  →  DRIVER_ASSIGNED  →  ORDER_DELIVERED
      └──────────────┴──────────→  ORDER_CANCELLED
```

## Credits

Project by Harsh Dubey and Deep Singh Deo.
