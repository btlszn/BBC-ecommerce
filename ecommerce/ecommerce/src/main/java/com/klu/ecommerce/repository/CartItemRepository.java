package com.klu.ecommerce.repository;

import com.klu.ecommerce.model.CartItem;
import com.klu.ecommerce.model.Customer;
import com.klu.ecommerce.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByCustomer(Customer customer);
    Optional<CartItem> findByCustomerAndProduct(Customer customer, Product product);
    void deleteByCustomer(Customer customer);
}