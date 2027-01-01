package com.food.order.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/** Talks to menu-service over HTTP. Order service never reads the menu database directly. */
@Component
public class MenuClient {

    private final RestClient rest;

    public MenuClient(RestClient.Builder builder, @Value("${services.menu.url}") String menuUrl) {
        this.rest = builder.baseUrl(menuUrl).build();
    }

    /** Returns the menu item, or null if it does not exist. */
    public MenuItemDto getItem(Long id) {
        try {
            return rest.get().uri("/menu/{id}", id).retrieve().body(MenuItemDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }
}
