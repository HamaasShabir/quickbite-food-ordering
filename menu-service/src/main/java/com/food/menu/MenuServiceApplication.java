package com.food.menu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * MENU SERVICE (port 8081)
 * Bounded context: "Catalog" - owns restaurants' food items and prices.
 * No other service touches this data directly; they must call this API.
 */
@SpringBootApplication
public class MenuServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MenuServiceApplication.class, args);
    }
}
