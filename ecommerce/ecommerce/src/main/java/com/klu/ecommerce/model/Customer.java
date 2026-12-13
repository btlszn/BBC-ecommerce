package com.klu.ecommerce.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@DiscriminatorValue("CUSTOMER")
public class Customer extends User {

    private String shippingAddress;
    private String phone;

    @Override
    public String getRoleName() {
        return "Müşteri";
    }

    @Override
    public String getDashboardPath() {
        return "/shop";
    }
}