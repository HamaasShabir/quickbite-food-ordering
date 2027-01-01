package com.food.order.command;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.order.client.DeliveryClient;
import com.food.order.client.DeliveryDto;
import com.food.order.client.MenuClient;
import com.food.order.client.MenuItemDto;
import com.food.order.domain.EventTypes;
import com.food.order.domain.OrderEvent;
import com.food.order.domain.OrderEventRepository;
import com.food.order.query.OrderProjector;

/**
 * COMMAND side of CQRS. Validates a command, then APPENDS an event to the event store.
 * After saving, the event is handed to the projector so the read model stays up to date.
 */
@Service
public class OrderCommandService {

    private static final Logger log = LoggerFactory.getLogger(OrderCommandService.class);

    private final OrderEventRepository events;
    private final OrderProjector projector;
    private final MenuClient menuClient;
    private final DeliveryClient deliveryClient;
    private final ObjectMapper mapper;

    public OrderCommandService(OrderEventRepository events, OrderProjector projector,
                               MenuClient menuClient, DeliveryClient deliveryClient, ObjectMapper mapper) {
        this.events = events;
        this.projector = projector;
        this.menuClient = menuClient;
        this.deliveryClient = deliveryClient;
        this.mapper = mapper;
    }

    public String placeOrder(PlaceOrderCommand cmd) {
        if (cmd.customerName() == null || cmd.customerName().isBlank()) {
            throw new IllegalArgumentException("customerName is required");
        }
        if (cmd.address() == null || cmd.address().isBlank()) {
            throw new IllegalArgumentException("address is required");
        }
        if (cmd.items() == null || cmd.items().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        // 1. Validate items and prices with the Menu Service (its data, its rules)
        double total = 0;
        List<String> lines = new ArrayList<>();
        for (PlaceOrderCommand.Line line : cmd.items()) {
            if (line.quantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be at least 1");
            }
            MenuItemDto item = menuClient.getItem(line.menuItemId());
            if (item == null || !item.available()) {
                throw new IllegalArgumentException("Menu item not available: " + line.menuItemId());
            }
            total += item.price() * line.quantity();
            lines.add(line.quantity() + " x " + item.name());
        }

        // 2. Record the OrderPlaced event
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("customerName", cmd.customerName());
        data.put("address", cmd.address());
        data.put("items", String.join(", ", lines));
        data.put("total", total);
        record(orderId, EventTypes.ORDER_PLACED, data);

        // 3. Ask the Delivery Service for a driver
        try {
            DeliveryDto delivery = deliveryClient.requestDelivery(orderId, cmd.address());
            record(orderId, EventTypes.DRIVER_ASSIGNED,
                    Map.of("driver", delivery.driver(), "deliveryId", delivery.id()));
        } catch (Exception e) {
            // Order is still saved; a driver can be assigned later. The services stay loosely coupled.
            log.warn("Delivery service unavailable for order {}: {}", orderId, e.getMessage());
        }
        return orderId;
    }

    public void markDelivered(String orderId) {
        requireExists(orderId);
        record(orderId, EventTypes.ORDER_DELIVERED, Map.of());
    }

    public void cancel(String orderId) {
        List<OrderEvent> history = requireExists(orderId);
        boolean delivered = history.stream().anyMatch(e -> e.getType().equals(EventTypes.ORDER_DELIVERED));
        if (delivered) {
            throw new IllegalArgumentException("Delivered orders cannot be cancelled");
        }
        record(orderId, EventTypes.ORDER_CANCELLED, Map.of());
    }

    private List<OrderEvent> requireExists(String orderId) {
        List<OrderEvent> history = events.findByOrderIdOrderByIdAsc(orderId);
        if (history.isEmpty()) {
            throw new NoSuchElementException("Order not found: " + orderId);
        }
        return history;
    }

    private void record(String orderId, String type, Map<String, Object> data) {
        try {
            OrderEvent saved = events.save(new OrderEvent(orderId, type, mapper.writeValueAsString(data)));
            projector.apply(saved);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialise event", e);
        }
    }
}
