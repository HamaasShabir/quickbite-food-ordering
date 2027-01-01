# 2. SEED(S) Process – Actors, Jobs To Be Done, Actions & Queries

SEED(S) = *Seven Essential Evolutions of Design for Services*. We applied the steps as follows.

## Step 1 – Identify Actors

| Actor | Who they are |
|---|---|
| **Customer** | Browses menu, places and tracks orders |
| **Restaurant Owner** | Maintains the menu |
| **Delivery Driver** | Delivers the food |
| **Order Service (system actor)** | Asks other services for data |

## Step 2 – Identify Jobs To Be Done (JTBD)

Format: *When [situation], I want to [motivation], so I can [outcome].*

| # | Actor | Job To Be Done |
|---|---|---|
| J1 | Customer | When I'm hungry, I want to **see what food is available**, so I can choose a meal. |
| J2 | Customer | When I've chosen food, I want to **place an order**, so I get it delivered. |
| J3 | Customer | After ordering, I want to **track my order**, so I know when it arrives. |
| J4 | Customer | If I change my mind, I want to **cancel my order**, so I'm not charged. |
| J5 | Restaurant Owner | When I add a dish, I want to **publish it to the menu**, so customers can order it. |
| J6 | Restaurant Owner | When a dish runs out, I want to **mark it sold out**, so nobody orders it. |
| J7 | Driver | When an order is ready, I want to **be assigned to it**, so I know what to deliver. |
| J8 | Driver | When I hand over food, I want to **mark it delivered**, so the customer is updated. |

## Step 3 – Interaction patterns
See the sequence diagrams in [03-sequence-diagrams.md](03-sequence-diagrams.md).

## Step 4 – Derive Actions and Queries from JTBDs

**Query** = reads data, changes nothing. **Action** = changes state.

| JTBD | Type | Endpoint | Service |
|---|---|---|---|
| J1 | Query | `GET /menu` , `GET /menu/{id}` | menu |
| J2 | Action | `POST /orders` | order |
| J3 | Query | `GET /orders/{id}` , `GET /orders/{id}/events` | order |
| J4 | Action | `POST /orders/{id}/cancel` | order |
| J5 | Action | `POST /menu` | menu |
| J6 | Action | `PATCH /menu/{id}/availability` | menu |
| J7 | Action | `POST /deliveries` | delivery |
| J8 | Action | `POST /deliveries/{id}/complete` → `POST /orders/{id}/delivered` | delivery → order |

## Step 5 – Describe each as a specification with an Open Standard
Every action and query is described in **OpenAPI 3.0** in [`/api-specs`](../api-specs).

## Step 6 – Get feedback on the API spec
Paste any file from `/api-specs` into https://editor.swagger.io to view and review it before coding.

## Step 7 – Implement the microservices
See `menu-service/`, `order-service/`, `delivery-service/`.
