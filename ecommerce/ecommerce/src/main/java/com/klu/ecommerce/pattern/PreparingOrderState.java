package com.klu.ecommerce.pattern;

import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.OrderStatus;

public class PreparingOrderState implements OrderState {
    @Override
    public void confirm(Order order) {
        throw new IllegalStateException("Hazırlanan sipariş tekrar onaylanamaz.");
    }

    @Override
    public void prepare(Order order) {
        throw new IllegalStateException("Sipariş zaten hazırlanıyor.");
    }

    @Override
    public void ship(Order order) {
        order.setStatus(OrderStatus.SHIPPED);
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
