package com.klu.ecommerce.pattern;

public interface ShippingStrategy {
    String getStrategyName();
    double calculateShippingCost(double orderSubtotal);
}