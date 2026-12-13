package com.klu.ecommerce.pattern;

import com.klu.ecommerce.model.Order;
import org.springframework.stereotype.Component;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.List;

@Component
public class NotificationObserver implements OrderObserver {

    private final LinkedList<String> activityLogs = new LinkedList<>();

    @Override
    public void onOrderStatusChanged(Order order, String eventType) {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String message = String.format("[%s] Sipariş #%s (%s) -> Yeni Durum: %s",
                time,
                order.getOrderNumber(),
                order.getCustomer().getFullName(),
                order.getStatus().getLabel());
        activityLogs.addFirst(message);
        if (activityLogs.size() > 15) {
            activityLogs.removeLast();
        }
    }

    public List<String> getRecentLogs() {
        return activityLogs;
    }
}