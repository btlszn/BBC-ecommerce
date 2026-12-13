package com.klu.ecommerce.pattern;

public class ShippingContext {

    public static ShippingStrategy resolveStrategy(String shippingType) {
        if (shippingType == null) {
            return new StandardShippingStrategy();
        }
        return switch (shippingType.toUpperCase()) {
            case "EXPRESS" -> new ExpressShippingStrategy();
            case "PICKUP" -> new StorePickupStrategy();
            default -> new StandardShippingStrategy();
        };
    }
}