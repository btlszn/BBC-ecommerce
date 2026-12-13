package com.klu.ecommerce.pattern;

import com.klu.ecommerce.model.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderBuilder {

    private Customer customer;
    private final List<OrderItem> items = new ArrayList<>();
    private double subtotalAmount;
    private double shippingCost;
    private String paymentMethod;
    private String shippingMethod;
    private String shippingAddress;

    public OrderBuilder forCustomer(Customer customer) {
        this.customer = customer;
        this.shippingAddress = customer.getShippingAddress();
        return this;
    }

    public OrderBuilder addCartItems(List<CartItem> cartItems) {
        double sum = 0;
        for (CartItem ci : cartItems) {
            OrderItem oi = new OrderItem();
            oi.setProduct(ci.getProduct());
            oi.setQuantity(ci.getQuantity());
            oi.setUnitPrice(ci.getProduct().getPrice());
            this.items.add(oi);
            sum += oi.getLineTotal();
        }
        this.subtotalAmount = sum;
        return this;
    }

    public OrderBuilder withShipping(String shippingMethod, double shippingCost) {
        this.shippingMethod = shippingMethod;
        this.shippingCost = shippingCost;
        return this;
    }

    public OrderBuilder withPayment(String paymentMethod) {
        this.paymentMethod = paymentMethod;
        return this;
    }

    public OrderBuilder toAddress(String address) {
        if (address != null && !address.isBlank()) {
            this.shippingAddress = address;
        }
        return this;
    }

    public Order build() {
        Order order = new Order();
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setCustomer(this.customer);
        order.setSubtotalAmount(this.subtotalAmount);
        order.setShippingCost(this.shippingCost);
        order.setFinalAmount(this.subtotalAmount + this.shippingCost);
        order.setPaymentMethod(this.paymentMethod);
        order.setShippingMethod(this.shippingMethod);
        order.setShippingAddress(this.shippingAddress);
        order.setStatus(OrderStatus.PENDING);

        for (OrderItem item : this.items) {
            item.setOrder(order);
        }
        order.setItems(this.items);
        return order;
    }
}
