package com.food.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ORDER SERVICE (port 8082)
 * Bounded context: "Ordering".
 * Uses EVENT SOURCING (every change is stored as an event) and
 * CQRS (writes go through the command side, reads come from a separate read model).
 */
@SpringBootApplication
public class OrderServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
