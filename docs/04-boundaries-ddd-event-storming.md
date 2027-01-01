# 4. Finding Service Boundaries – DDD & Event Storming

## Event Storming session (simplified)

We wrote every **domain event** (orange sticky, past tense), then the **command** (blue) that causes it
and the **actor** (yellow) who issues it, on a timeline:

| Actor | Command | Domain Event | Bounded Context |
|---|---|---|---|
| Restaurant Owner | Add Menu Item | **MenuItemAdded** | Catalog |
| Restaurant Owner | Change Availability | **MenuItemSoldOut** | Catalog |
| Customer | Place Order | **OrderPlaced** | Ordering |
| Order Service | Request Delivery | **DriverAssigned** | Delivery → Ordering |
| Driver | Complete Delivery | **OrderDelivered** | Delivery → Ordering |
| Customer | Cancel Order | **OrderCancelled** | Ordering |

```mermaid
flowchart LR
    subgraph Catalog [Catalog context → menu-service]
        A1[Add Menu Item] --> E1([MenuItemAdded])
        A2[Change Availability] --> E2([MenuItemSoldOut])
    end
    subgraph Ordering [Ordering context → order-service]
        B1[Place Order] --> F1([OrderPlaced])
        B2[Cancel Order] --> F2([OrderCancelled])
    end
    subgraph Delivery [Delivery context → delivery-service]
        C1[Assign Driver] --> G1([DriverAssigned])
        C2[Complete Delivery] --> G2([OrderDelivered])
    end
    F1 --> C1
    G2 --> Ordering
```

## Domain-Driven Design result

Each clustered group of events = one **Bounded Context** = one **microservice**.

| Bounded Context | Aggregate | Ubiquitous language | Service |
|---|---|---|---|
| Catalog | MenuItem | item, price, available, sold out | menu-service |
| Ordering | Order | order, cart line, total, cancel | order-service |
| Delivery | Delivery | driver, assign, complete | delivery-service |

**Why these boundaries?** Each changes for a different reason and by a different team:
menu changes daily (restaurant), ordering rules change with business, delivery changes with logistics.
Note that "Order" means different things in each context – in Delivery it's just an `orderId` + `address`.
