package com.food.order.client;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Talks to delivery-service over HTTP. */
@Component
public class DeliveryClient {

    private final RestClient rest;

    public DeliveryClient(RestClient.Builder builder, @Value("${services.delivery.url}") String deliveryUrl) {
        this.rest = builder.baseUrl(deliveryUrl).build();
    }

    public DeliveryDto requestDelivery(String orderId, String address) {
        return rest.post()
                .uri("/deliveries")
                .body(Map.of("orderId", orderId, "address", address))
                .retrieve()
                .body(DeliveryDto.class);
    }
}
