package com.klu.ecommerce.pattern;

import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.OrderStatus;

public class PendingOrderState implements OrderState {
    @Override
    public void confirm(Order order) {
        order.setStatus(OrderStatus.CONFIRMED);
    }

    @Override
    public void prepare(Order order) {
        throw new IllegalStateException("Önce sipariş onaylanmalıdır.");
    }

    @Override
    public void ship(Order order) {
        throw new IllegalStateException("Onaylanmamış sipariş kargoya verilemez.");
    }

    @Override
    public void deliver(Order order) {
        throw new IllegalStateException("Kargoya verilmemiş sipariş teslim edilemez.");
    }

    @Override
    public void cancel(Order order) {
        order.setStatus(OrderStatus.CANCELLED);
    }
}