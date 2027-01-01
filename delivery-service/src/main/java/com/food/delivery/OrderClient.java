package com.food.delivery;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Tells the Order Service that an order was delivered. */
@Component
public class OrderClient {

    private final RestClient rest;

    public OrderClient(RestClient.Builder builder, @Value("${services.order.url}") String orderUrl) {
        this.rest = builder.baseUrl(orderUrl).build();
    }

    public void notifyDelivered(String orderId) {
        rest.post().uri("/orders/{id}/delivered", orderId).retrieve().toBodilessEntity();
    }
}
