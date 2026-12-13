package com.klu.ecommerce.pattern;

public interface PaymentProcessor {
    String getMethodName();
    String processPayment(double amount);
}