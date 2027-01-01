package com.food.order.domain;

/** The domain events discovered during Event Storming (see docs/04). */
public final class EventTypes {
    public static final String ORDER_PLACED = "ORDER_PLACED";
    public static final String DRIVER_ASSIGNED = "DRIVER_ASSIGNED";
    public static final String ORDER_DELIVERED = "ORDER_DELIVERED";
    public static final String ORDER_CANCELLED = "ORDER_CANCELLED";

    private EventTypes() {
    }
}
