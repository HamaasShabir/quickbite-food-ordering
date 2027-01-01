package com.food.delivery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * DELIVERY SERVICE (port 8083)
 * Bounded context: "Delivery" - assigns drivers and tracks deliveries.
 * This is the "second microservice" introduced into the project; it talks
 * to the Order Service only through its public API.
 */
@SpringBootApplication
public class DeliveryServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DeliveryServiceApplication.class, args);
    }
}
