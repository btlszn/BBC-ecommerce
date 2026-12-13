package com.klu.ecommerce.pattern;

import com.klu.ecommerce.model.Order;

public class CompletedOrCancelledState implements OrderState {
    @Override
    public void confirm(Order order) {
        throw new IllegalStateException("Tamamlanmış veya iptal edilmiş sipariş üzerinde işlem yapılamaz.");
    }

    @Override
    public void prepare(Order order) {
        throw new IllegalStateException("Tamamlanmış veya iptal edilmiş sipariş hazırlanamaz.");
    }

    @Override
    public void ship(Order order) {
        throw new IllegalStateException("Tamamlanmış veya iptal edilmiş sipariş kargolanamaz.");
    }

    @Override
    public void deliver(Order order) {
        throw new IllegalStateException("Tamamlanmış veya iptal edilmiş sipariş teslim edilemez.");
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Bu sipariş zaten sonlandırılmış.");
    }
}