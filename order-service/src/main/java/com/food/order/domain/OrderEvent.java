package com.food.order.domain;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * EVENT STORE row. Events are only ever appended, never updated or deleted.
 * The current state of an order is derived by replaying its events.
 */
@Entity
@Table(name = "order_events")
public class OrderEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String orderId;
    private String type;
    @Column(length = 4000)
    private String payload;
    private Instant occurredAt;

    protected OrderEvent() {
    }

    public OrderEvent(String orderId, String type, String payload) {
        this.orderId = orderId;
        this.type = type;
        this.payload = payload;
        this.occurredAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getOrderId() { return orderId; }
    public String getType() { return type; }
    public String getPayload() { return payload; }
    public Instant getOccurredAt() { return occurredAt; }
}
