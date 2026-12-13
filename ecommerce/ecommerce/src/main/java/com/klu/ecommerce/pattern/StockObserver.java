package com.klu.ecommerce.pattern;

import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.OrderItem;
import com.klu.ecommerce.model.Product;
import com.klu.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StockObserver implements OrderObserver {

    private final ProductRepository productRepository;

    @Override
    public void onOrderStatusChanged(Order order, String eventType) {
        if ("CREATED".equalsIgnoreCase(eventType)) {
            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                product.setStock(Math.max(0, product.getStock() - item.getQuantity()));
                productRepository.save(product);
            }
        } else if ("CANCEL".equalsIgnoreCase(eventType) || "CANCELLED".equalsIgnoreCase(eventType)) {
            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                product.setStock(product.getStock() + item.getQuantity());
                productRepository.save(product);
            }
        }
    }
}