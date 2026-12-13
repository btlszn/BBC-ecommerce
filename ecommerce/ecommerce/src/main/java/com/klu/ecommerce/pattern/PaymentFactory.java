package com.klu.ecommerce.pattern;

public class PaymentFactory {

    public static PaymentProcessor createPaymentProcessor(String type) {
        if (type == null) {
            return new CreditCardPayment();
        }
        return switch (type.toUpperCase()) {
            case "CREDIT_CARD" -> new CreditCardPayment();
            case "BANK_TRANSFER" -> new BankTransferPayment();
            case "CASH_ON_DELIVERY" -> new CashOnDeliveryPayment();
            default -> throw new IllegalArgumentException("Geçersiz ödeme yöntemi: " + type);
        };
    }
}