package com.klu.ecommerce.service;

import com.klu.ecommerce.model.CartItem;
import com.klu.ecommerce.model.Customer;
import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.OrderStatus;
import com.klu.ecommerce.pattern.*;
import com.klu.ecommerce.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final OrderEventManager eventManager;

    @Transactional
    public String placeOrder(Customer customer, String paymentType, String shippingType, String customAddress) {
        List<CartItem> cartItems = cartService.getCustomerCart(customer);
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Sepetiniz boş, sipariş oluşturulamaz.");
        }

        for (CartItem ci : cartItems) {
            if (!ci.getProduct().isActive()) {
                throw new IllegalStateException(ci.getProduct().getName() + " satışa kapalı.");
            }
            if (ci.getProduct().getStock() < ci.getQuantity()) {
                throw new IllegalStateException(ci.getProduct().getName() + " ürününde yeterli stok kalmadı.");
            }
        }

        double subtotal = cartService.calculateCartSubtotal(cartItems);
        ShippingStrategy shippingStrategy = ShippingContext.resolveStrategy(shippingType);
        double shippingCost = shippingStrategy.calculateShippingCost(subtotal);

        PaymentProcessor paymentProcessor = PaymentFactory.createPaymentProcessor(paymentType);
        String paymentReceipt = paymentProcessor.processPayment(subtotal + shippingCost);

        Order order = new OrderBuilder()
                .forCustomer(customer)
                .addCartItems(cartItems)
                .withShipping(shippingStrategy.getStrategyName(), shippingCost)
                .withPayment(paymentProcessor.getMethodName())
                .toAddress(customAddress)
                .build();

        Order savedOrder = orderRepository.save(order);
        eventManager.notifyObservers(savedOrder, "CREATED");
        cartService.clearCart(customer);
        return paymentReceipt;
    }

    @Transactional
    public void cancelCustomerOrder(Long orderId, Customer customer) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Sipariş bulunamadı."));
        if (!order.getCustomer().getId().equals(customer.getId())) {
            throw new SecurityException("Başka bir müşteriye ait siparişi iptal edemezsiniz.");
        }
        changeOrderState(orderId, "CANCEL");
    }

    @Transactional
    public void changeOrderState(Long orderId, String action) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Sipariş bulunamadı."));

        OrderState currentState = OrderStateResolver.getState(order);

        switch (action.toUpperCase()) {
            case "CONFIRM" -> currentState.confirm(order);
            case "PREPARE" -> currentState.prepare(order);
            case "SHIP" -> currentState.ship(order);
            case "DELIVER" -> currentState.deliver(order);
            case "CANCEL" -> currentState.cancel(order);
            default -> throw new IllegalArgumentException("Geçersiz sipariş işlemi: " + action);
        }

        orderRepository.save(order);
        eventManager.notifyObservers(order, action.toUpperCase());
    }

    public List<Order> getCustomerOrders(Customer customer) {
        return orderRepository.findByCustomerOrderByCreatedAtDesc(customer);
    }

    public List<Order> filterOrders(String customerName, String status, String dateStr) {
        LocalDate filterDate = (dateStr != null && !dateStr.isBlank()) ? LocalDate.parse(dateStr) : null;
        return orderRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(o -> customerName == null || customerName.isBlank() ||
                        o.getCustomer().getFullName().toLowerCase().contains(customerName.trim().toLowerCase()))
                .filter(o -> status == null || status.isBlank() || "ALL".equalsIgnoreCase(status) ||
                        o.getStatus().name().equalsIgnoreCase(status))
                .filter(o -> filterDate == null ||
                        (o.getCreatedAt() != null && o.getCreatedAt().toLocalDate().equals(filterDate)))
                .toList();
    }

    public OrderStatus[] getAllStatuses() {
        return OrderStatus.values();
    }
}