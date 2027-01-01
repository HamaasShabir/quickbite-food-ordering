# 1. What are Microservices? – Architecture of QuickBite

**Microservices** = an application built as a set of **small, independently deployable services**,
each owning **one business capability** and **its own data**, talking over the network (HTTP/REST here).

## Monolith vs Microservices (why we split)

| Monolith | QuickBite microservices |
|---|---|
| One big app and one database | 3 small apps, 3 databases |
| One change → redeploy everything | Deploy only the service that changed |
| Teams step on each other (high coordination cost) | Each team owns one service (low coordination cost) |
| One crash can take the whole system down | Delivery service down → orders still accepted |

## System diagram

```mermaid
flowchart LR
    U[Customer / Browser] --> FE[Frontend<br/>nginx :8080]
    FE -->|/api/menu-service| M[Menu Service<br/>:8081]
    FE -->|/api/order-service| O[Order Service<br/>:8082]
    FE -->|/api/delivery-service| D[Delivery Service<br/>:8083]
    O -->|validate items & prices| M
    O -->|assign driver| D
    D -->|order delivered| O
    M --- MDB[(menudb<br/>H2)]
    O --- ODB[(orderdb<br/>event store + read model)]
    D --- DDB[(deliverydb<br/>H2)]
```

## Services

| Service | Port | Responsibility | Data it owns |
|---|---|---|---|
| menu-service | 8081 | Food items, prices, availability | `menu_item` |
| order-service | 8082 | Place / cancel / track orders | `order_events` (event store), `order_view` (read model) |
| delivery-service | 8083 | Assign drivers, complete deliveries | `delivery` |
| frontend | 8080 | Web UI + reverse proxy to services | – |

**Tech:** Java 17, Spring Boot 3, Spring Data JPA, H2 (in-memory), Docker, nginx.
