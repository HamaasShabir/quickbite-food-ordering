# 5. Dealing with the Data – Embedded Data, Event Sourcing & CQRS

## Microservices embed their data

Each service has its **own private H2 database**. No service reads another service's tables.

| Service | Database | Tables |
|---|---|---|
| menu-service | `jdbc:h2:mem:menudb` | `menu_item` |
| order-service | `jdbc:h2:mem:orderdb` | `order_events`, `order_view` |
| delivery-service | `jdbc:h2:mem:deliverydb` | `delivery` |

When order-service needs a price, it **asks menu-service over HTTP** (`MenuClient`) instead of joining tables.
This keeps every service **independently deployable**: menu-service can change its schema freely.

> H2 console for each service: `http://localhost:808X/h2-console` (JDBC URL from the table above, user `sa`, no password).

## Event Sourcing (order-service)

Instead of storing "current status" and overwriting it, we **append an event for every change**:

```
id | orderId       | type             | payload
1  | ORD-1A2B3C4D  | ORDER_PLACED     | {"customerName":"Harsh","items":"2 x Margherita Pizza","total":498.0,...}
2  | ORD-1A2B3C4D  | DRIVER_ASSIGNED  | {"driver":"Priya","deliveryId":1}
3  | ORD-1A2B3C4D  | ORDER_DELIVERED  | {}
```

Benefits: full audit history, the state can be rebuilt at any time, easy to debug "what happened?".
Code: `domain/OrderEvent.java`, `domain/OrderEventRepository.java`.

## CQRS – Command Query Responsibility Segregation

```mermaid
flowchart LR
    C[Client] -->|POST commands| CC[OrderCommandController]
    CC --> CS[OrderCommandService<br/>validate + append event]
    CS --> ES[(order_events<br/>WRITE model)]
    CS --> P[OrderProjector]
    P --> RM[(order_view<br/>READ model)]
    C -->|GET queries| QC[OrderQueryController]
    QC --> QS[OrderQueryService]
    QS --> RM
```

* **Command side** (`command/`): `placeOrder`, `cancel`, `markDelivered` → only append events.
* **Query side** (`query/`): `GET /orders`, `GET /orders/{id}` → read the flat `order_view` table.
* **Projector** converts each event into an update of the read model.

### Demo: rebuild the read model from events

```bash
curl -X POST http://localhost:8082/orders/rebuild-read-model
```
This **deletes** `order_view` and recreates it purely by replaying `order_events` – proving the events
are the single source of truth.
