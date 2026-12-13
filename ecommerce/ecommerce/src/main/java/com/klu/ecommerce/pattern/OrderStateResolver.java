package com.klu.ecommerce.pattern;

import com.klu.ecommerce.model.Order;

public class OrderStateResolver {

    public static OrderState getState(Order order) {
        return switch (order.getStatus()) {
            case PENDING -> new PendingOrderState();
            case CONFIRMED -> new ConfirmedOrderState();
            case PREPARING -> new PreparingOrderState();
            case SHIPPED -> new ShippedOrderState();
            case DELIVERED, CANCELLED -> new CompletedOrCancelledState();
        };
    }
}