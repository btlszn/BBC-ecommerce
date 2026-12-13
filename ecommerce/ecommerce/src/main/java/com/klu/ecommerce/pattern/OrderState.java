package com.klu.ecommerce.pattern;

import com.klu.ecommerce.model.Order;

public interface OrderState {
    void confirm(Order order);
    void prepare(Order order);
    void ship(Order order);
    void deliver(Order order);
    void cancel(Order order);
}