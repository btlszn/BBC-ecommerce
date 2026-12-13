package com.klu.ecommerce.model;

public enum OrderStatus {
    PENDING("Oluşturuldu"),
    CONFIRMED("Onaylandı"),
    PREPARING("Hazırlanıyor"),
    SHIPPED("Kargoya Verildi"),
    DELIVERED("Teslim Edildi"),
    CANCELLED("İptal Edildi");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}