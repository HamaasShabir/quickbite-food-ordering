# 3. Discovering Interaction Patterns with Sequence Diagrams

## A. Customer places an order (J1 + J2 + J7)

```mermaid
sequenceDiagram
    actor C as Customer
    participant FE as Frontend
    participant M as Menu Service
    participant O as Order Service
    participant D as Delivery Service

    C->>FE: Open app
    FE->>M: GET /menu
    M-->>FE: list of items
    C->>FE: Add items, click "Place Order"
    FE->>O: POST /orders {customerName, address, items}
    loop for each item
        O->>M: GET /menu/{id}
        M-->>O: name, price, available
    end
    O->>O: append ORDER_PLACED event + update read model
    O->>D: POST /deliveries {orderId, address}
    D-->>O: {deliveryId, driver}
    O->>O: append DRIVER_ASSIGNED event
    O-->>FE: 201 {orderId}
    FE-->>C: "Order placed: ORD-xxxx"
```

## B. Driver completes the delivery (J8)

```mermaid
sequenceDiagram
    actor Dr as Driver
    participant D as Delivery Service
    participant O as Order Service

    Dr->>D: POST /deliveries/{id}/complete
    D->>D: status = DELIVERED
    D->>O: POST /orders/{orderId}/delivered
    O->>O: append ORDER_DELIVERED event
    O-->>D: 200
    D-->>Dr: 200 delivery
```

## C. Customer tracks the order (J3) – query side only

```mermaid
sequenceDiagram
    actor C as Customer
    participant O as Order Service
    C->>O: GET /orders/{orderId}
    O-->>C: read model (status, driver, total)
    C->>O: GET /orders/{orderId}/events
    O-->>C: full event history
```
