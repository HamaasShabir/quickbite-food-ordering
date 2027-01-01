package com.food.order.api;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.*;

import com.food.order.domain.OrderEvent;
import com.food.order.query.OrderQueryService;
import com.food.order.query.OrderView;

/** QUERIES - they only read from the read model / event store. */
@RestController
@RequestMapping("/orders")
@CrossOrigin
public class OrderQueryController {

    private final OrderQueryService queries;

    public OrderQueryController(OrderQueryService queries) {
        this.queries = queries;
    }

    @GetMapping
    public List<OrderView> allOrders() {
        return queries.allOrders();
    }

    @GetMapping("/{orderId}")
    public OrderView order(@PathVariable String orderId) {
        return queries.getOrder(orderId);
    }

    @GetMapping("/{orderId}/events")
    public List<OrderEvent> events(@PathVariable String orderId) {
        return queries.history(orderId);
    }

    @PostMapping("/rebuild-read-model")
    public Map<String, Object> rebuild() {
        return Map.of("eventsReplayed", queries.rebuildReadModel());
    }
}
