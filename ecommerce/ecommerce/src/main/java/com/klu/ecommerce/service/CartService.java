package com.klu.ecommerce.service;

import com.klu.ecommerce.model.CartItem;
import com.klu.ecommerce.model.Customer;
import com.klu.ecommerce.model.Product;
import com.klu.ecommerce.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductService productService;

    public List<CartItem> getCustomerCart(Customer customer) {
        return cartItemRepository.findByCustomer(customer);
    }

    public void addToCart(Customer customer, Long productId, int quantity) {
        Product product = productService.getById(productId);
        if (!product.isActive()) {
            throw new IllegalStateException("Bu ürün şu anda satışta değil.");
        }
        if (quantity <= 0 || product.getStock() < quantity) {
            throw new IllegalStateException("Yetersiz stok! Mevcut stok: " + product.getStock());
        }

        CartItem item = cartItemRepository.findByCustomerAndProduct(customer, product)
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setCustomer(customer);
                    newItem.setProduct(product);
                    newItem.setQuantity(0);
                    return newItem;
                });

        int updatedQty = item.getQuantity() + quantity;
        if (updatedQty > product.getStock()) {
            throw new IllegalStateException("Sepetteki miktar mevcut stoğu (" + product.getStock() + ") aşamaz.");
        }
        item.setQuantity(updatedQty);
        cartItemRepository.save(item);
    }

    public void updateQuantity(Long cartItemId, Customer customer, int quantity) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Sepet ürünü bulunamadı."));
        if (!item.getCustomer().getId().equals(customer.getId())) {
            throw new SecurityException("Bu sepet öğesine erişim yetkiniz yok.");
        }
        if (quantity <= 0) {
            cartItemRepository.delete(item);
            return;
        }
        if (quantity > item.getProduct().getStock()) {
            throw new IllegalStateException("Stok sınırını (" + item.getProduct().getStock() + ") aşamazsınız.");
        }
        item.setQuantity(quantity);
        cartItemRepository.save(item);
    }

    public void removeFromCart(Long cartItemId, Customer customer) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Sepet ürünü bulunamadı."));
        if (!item.getCustomer().getId().equals(customer.getId())) {
            throw new SecurityException("Bu sepet öğesini silme yetkiniz yok.");
        }
        cartItemRepository.delete(item);
    }

    public double calculateCartSubtotal(List<CartItem> items) {
        return items.stream().mapToDouble(CartItem::getSubtotal).sum();
    }

    @Transactional
    public void clearCart(Customer customer) {
        cartItemRepository.deleteByCustomer(customer);
    }
}