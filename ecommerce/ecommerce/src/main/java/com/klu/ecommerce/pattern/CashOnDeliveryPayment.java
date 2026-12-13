package com.klu.ecommerce.pattern;

public class CashOnDeliveryPayment implements PaymentProcessor {
    @Override
    public String getMethodName() {
        return "Kapıda Ödeme";
    }

    @Override
    public String processPayment(double amount) {
        return String.format("Kapıda ödeme seçildi. Teslimatta %.2f ₺ tahsil edilecek.", amount);
    }
}