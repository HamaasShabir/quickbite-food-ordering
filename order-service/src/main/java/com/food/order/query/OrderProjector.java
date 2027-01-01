package com.food.order.query;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.order.domain.EventTypes;
import com.food.order.domain.OrderEvent;

/**
 * PROJECTOR: turns events (write side) into the read model (query side).
 */
@Component
public class OrderProjector {

    private final OrderViewRepository views;
    private final ObjectMapper mapper;

    public OrderProjector(OrderViewRepository views, ObjectMapper mapper) {
        this.views = views;
        this.mapper = mapper;
    }

    public void apply(OrderEvent event) {
        Map<String, Object> data = parse(event.getPayload());
        OrderView view = views.findById(event.getOrderId()).orElseGet(() -> {
            OrderView v = new OrderView();
            v.setOrderId(event.getOrderId());
            return v;
        });

        switch (event.getType()) {
            case EventTypes.ORDER_PLACED -> {
                view.setCustomerName((String) data.get("customerName"));
                view.setAddress((String) data.get("address"));
                view.setItems((String) data.get("items"));
                view.setTotal(((Number) data.get("total")).doubleValue());
                view.setStatus("PLACED");
            }
            case EventTypes.DRIVER_ASSIGNED -> {
                view.setDriver((String) data.get("driver"));
                view.setDeliveryId(((Number) data.get("deliveryId")).longValue());
                view.setStatus("OUT_FOR_DELIVERY");
            }
            case EventTypes.ORDER_DELIVERED -> view.setStatus("DELIVERED");
            case EventTypes.ORDER_CANCELLED -> view.setStatus("CANCELLED");
            default -> { /* unknown events are ignored */ }
        }
        view.setLastUpdated(event.getOccurredAt());
        views.save(view);
    }

    private Map<String, Object> parse(String json) {
        try {
            return mapper.readValue(json, new TypeReference<Map<String, Object>>() { });
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Bad event payload: " + json, e);
        }
    }
}
