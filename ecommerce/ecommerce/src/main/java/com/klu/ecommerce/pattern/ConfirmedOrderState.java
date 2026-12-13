package com.klu.ecommerce.pattern;

import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.OrderStatus;

public class ConfirmedOrderState implements OrderState {
    @Override
    public void confirm(Order order) {
        throw new IllegalStateException("Sipariş zaten onaylanmış durumda.");
    }

    @Override
    public void prepare(Order order) {
        order.setStatus(OrderStatus.PREPARING);
    }

    @Override
    public void ship(Order order) {
        throw new IllegalStateException("Sipariş önce hazırlanmalıdır.");
    }

    @Override
    public void deliver(Order order) {
        throw new IllegalStateException("Sipariş henüz teslim edilemez.");
    }

    @Override
    public void cancel(Order order) {
        order.setStatus(OrderStatus.CANCELLED);
    }
}