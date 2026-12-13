package com.klu.ecommerce.pattern;

public class CreditCardPayment implements PaymentProcessor {
    @Override
    public String getMethodName() {
        return "Kredi / Banka Kartı";
    }

    @Override
    public String processPayment(double amount) {
        return String.format("Kredi Kartı ile %.2f ₺ tahsil edildi (3D Secure Onaylı).", amount);
    }
}