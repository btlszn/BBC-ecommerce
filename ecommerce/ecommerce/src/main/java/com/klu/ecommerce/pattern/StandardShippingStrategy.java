package com.klu.ecommerce.pattern;

public class StandardShippingStrategy implements ShippingStrategy {
    @Override
    public String getStrategyName() {
        return "Standart Kargo (2-4 İş Günü)";
    }

    @Override
    public double calculateShippingCost(double orderSubtotal) {
        double limit = SystemConfigManager.getInstance().getFreeShippingThreshold();
        return orderSubtotal >= limit ? 0.0 : 59.90;
    }
}