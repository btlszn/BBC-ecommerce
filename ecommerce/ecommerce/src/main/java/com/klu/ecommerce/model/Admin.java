package com.klu.ecommerce.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {

    private String department;

    @Override
    public String getRoleName() {
        return "Yönetici";
    }

    @Override
    public String getDashboardPath() {
        return "/admin";
    }
}