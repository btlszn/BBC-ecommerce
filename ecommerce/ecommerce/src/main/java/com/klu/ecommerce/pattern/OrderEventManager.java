package com.klu.ecommerce.pattern;

import com.klu.ecommerce.model.Order;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderEventManager {

    private final StockObserver stockObserver;
    private final NotificationObserver notificationObserver;
    private final List<OrderObserver> observers = new ArrayList<>();

    @PostConstruct
    public void initObservers() {
        observers.add(stockObserver);
        observers.add(notificationObserver);
    }

    public void notifyObservers(Order order, String eventType) {
        for (OrderObserver observer : observers) {
            observer.onOrderStatusChanged(order, eventType);
        }
    }
}