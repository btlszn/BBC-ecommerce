package com.klu.ecommerce.pattern;

public class BankTransferPayment implements PaymentProcessor {
    @Override
    public String getMethodName() {
        return "Havale / EFT";
    }

    @Override
    public String processPayment(double amount) {
        return String.format("Havale/EFT bildirimi alındı (%.2f ₺). Ödeme kontrolü bekleniyor.", amount);
    }
}