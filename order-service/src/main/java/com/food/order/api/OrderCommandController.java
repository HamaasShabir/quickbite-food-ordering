package com.food.order.api;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.food.order.command.OrderCommandService;
import com.food.order.command.PlaceOrderCommand;

/** ACTIONS (commands) - they change state. */
@RestController
@RequestMapping("/orders")
@CrossOrigin
public class OrderCommandController {

    private final OrderCommandService commands;

    public OrderCommandController(OrderCommandService commands) {
        this.commands = commands;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> placeOrder(@RequestBody PlaceOrderCommand cmd) {
        return Map.of("orderId", commands.placeOrder(cmd));
    }

    @PostMapping("/{orderId}/delivered")
    public Map<String, String> delivered(@PathVariable String orderId) {
        commands.markDelivered(orderId);
        return Map.of("orderId", orderId, "status", "DELIVERED");
    }

    @PostMapping("/{orderId}/cancel")
    public Map<String, String> cancel(@PathVariable String orderId) {
        commands.cancel(orderId);
        return Map.of("orderId", orderId, "status", "CANCELLED");
    }
}
