package com.klu.ecommerce.pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SystemConfigManager {

    private static volatile SystemConfigManager instance;

    private String storeName;
    private String currency;
    private double freeShippingThreshold;
    private double taxRate;

    private SystemConfigManager() {
        this.storeName = "BBC Store";
        this.currency = "₺";
        this.freeShippingThreshold = 1000.0;
        this.taxRate = 0.20;
    }

    public static SystemConfigManager getInstance() {
        if (instance == null) {
            synchronized (SystemConfigManager.class) {
                if (instance == null) {
                    instance = new SystemConfigManager();
                }
            }
        }
        return instance;
    }
}