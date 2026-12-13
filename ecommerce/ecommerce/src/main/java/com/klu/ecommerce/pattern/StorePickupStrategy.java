package com.klu.ecommerce.pattern;

public class StorePickupStrategy implements ShippingStrategy {
    @Override
    public String getStrategyName() {
        return "Mağazadan Teslim Al (Ücretsiz)";
    }

    @Override
    public double calculateShippingCost(double orderSubtotal) {
        return 0.0;
    }
}