package com.food.order.command;

import java.util.List;

public record PlaceOrderCommand(String customerName, String address, List<Line> items) {

    public record Line(Long menuItemId, int quantity) {
    }
}
