package com.klu.ecommerce.repository;

import com.klu.ecommerce.model.Customer;
import com.klu.ecommerce.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerOrderByCreatedAtDesc(Customer customer);
    List<Order> findAllByOrderByCreatedAtDesc();
}