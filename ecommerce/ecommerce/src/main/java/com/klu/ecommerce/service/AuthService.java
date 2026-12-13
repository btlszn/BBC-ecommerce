package com.klu.ecommerce.service;

import com.klu.ecommerce.model.Customer;
import com.klu.ecommerce.model.User;
import com.klu.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    public User authenticate(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Bu e-posta adresiyle kayıtlı kullanıcı bulunamadı."));
        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Hatalı şifre girdiniz.");
        }
        return user;
    }

    public Customer registerCustomer(String fullName, String email, String password, String address, String phone) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Bu e-posta adresi zaten kullanılıyor.");
        }
        Customer customer = new Customer();
        customer.setFullName(fullName);
        customer.setEmail(email);
        customer.setPassword(password);
        customer.setShippingAddress(address);
        customer.setPhone(phone);
        return userRepository.save(customer);
    }

    public Customer updateCustomerProfile(Long customerId, String fullName, String phone, String shippingAddress) {
        User user = userRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Kullanıcı bulunamadı."));
        if (!(user instanceof Customer customer)) {
            throw new IllegalArgumentException("Yalnızca müşteri profili güncellenebilir.");
        }
        customer.setFullName(fullName);
        customer.setPhone(phone);
        customer.setShippingAddress(shippingAddress);
        return (Customer) userRepository.save(customer);
    }
}