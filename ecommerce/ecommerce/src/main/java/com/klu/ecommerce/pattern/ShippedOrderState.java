package com.klu.ecommerce.pattern;

import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.OrderStatus;

public class ShippedOrderState implements OrderState {
    @Override
    public void confirm(Order order) {
        throw new IllegalStateException("Kargodaki sipariş onaylanamaz.");
    }

    @Override
    public void prepare(Order order) {
        throw new IllegalStateException("Kargodaki sipariş hazırlama aşamasına alınamaz.");
    }

    @Override
    public void ship(Order order) {
        throw new IllegalStateException("Sipariş zaten kargoda.");
    }

    @Override
    public void deliver(Order order) {
        order.setStatus(OrderStatus.DELIVERED);
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Kargoya verilmiş sipariş iptal edilemez.");
    }
}