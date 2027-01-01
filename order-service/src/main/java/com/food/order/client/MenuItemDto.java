package com.food.order.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MenuItemDto(Long id, String name, double price, boolean available) {
}
