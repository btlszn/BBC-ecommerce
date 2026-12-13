package com.klu.ecommerce.pattern;

public class ExpressShippingStrategy implements ShippingStrategy {
    @Override
    public String getStrategyName() {
        return "Hızlı Kargo (Aynı Gün / Ertesi Gün)";
    }

    @Override
    public double calculateShippingCost(double orderSubtotal) {
        return 129.90;
    }
}