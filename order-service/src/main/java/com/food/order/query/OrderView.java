package com.food.order.query;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * READ MODEL (the "Q" in CQRS).
 * A flat, query-friendly table built from events by OrderProjector.
 * It can be thrown away and rebuilt at any time from the event store.
 */
@Entity
@Table(name = "order_view")
public class OrderView {

    @Id
    private String orderId;
    private String customerName;
    private String address;
    @Column(length = 2000)
    private String items;
    private double total;
    private String status;
    private String driver;
    private Long deliveryId;
    private Instant lastUpdated;

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getItems() { return items; }
    public void setItems(String items) { this.items = items; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDriver() { return driver; }
    public void setDriver(String driver) { this.driver = driver; }
    public Long getDeliveryId() { return deliveryId; }
    public void setDeliveryId(Long deliveryId) { this.deliveryId = deliveryId; }
    public Instant getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Instant lastUpdated) { this.lastUpdated = lastUpdated; }
}
