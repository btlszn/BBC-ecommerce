package com.klu.ecommerce.pattern;

import com.klu.ecommerce.model.Order;

public interface OrderObserver {
    void onOrderStatusChanged(Order order, String eventType);
}