package com.klu.ecommerce.service;

import com.klu.ecommerce.model.Category;
import com.klu.ecommerce.model.Product;
import com.klu.ecommerce.repository.CategoryRepository;
import com.klu.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public List<Product> searchCustomerProducts(String keyword, String category, Double minPrice, Double maxPrice) {
        return productRepository.findAll().stream()
                .filter(p -> !Boolean.FALSE.equals(p.isActive()))
                .filter(p -> keyword == null || keyword.isBlank() ||
                        p.getName().toLowerCase().contains(keyword.trim().toLowerCase()))
                .filter(p -> category == null || category.isBlank() || "ALL".equalsIgnoreCase(category) ||
                        (p.getCategory() != null && p.getCategory().equalsIgnoreCase(category.trim())))
                .filter(p -> minPrice == null || p.getPrice() >= minPrice)
                .filter(p -> maxPrice == null || p.getPrice() <= maxPrice)
                .toList();
    }

    public List<Product> searchAdminProducts(String keyword, String category) {
        return productRepository.findAll().stream()
                .filter(p -> keyword == null || keyword.isBlank() ||
                        p.getName().toLowerCase().contains(keyword.trim().toLowerCase()))
                .filter(p -> category == null || category.isBlank() || "ALL".equalsIgnoreCase(category) ||
                        (p.getCategory() != null && p.getCategory().equalsIgnoreCase(category.trim())))
                .toList();
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ürün bulunamadı."));
    }

    public Product saveProduct(Product product) {
        if (product.getImageUrl() == null || product.getImageUrl().isBlank()) {
            product.setImageUrl("https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600");
        }
        return productRepository.save(product);
    }

    public void updateProduct(Long id, String name, String description, double price, int stock, String category, boolean active) {
        Product p = getById(id);
        p.setName(name);
        p.setDescription(description);
        p.setPrice(price);
        p.setStock(Math.max(0, stock));
        p.setCategory(category);
        p.setActive(active);
        productRepository.save(p);
    }

    public void toggleActive(Long id) {
        Product p = getById(id);
        p.setActive(!p.isActive());
        productRepository.save(p);
    }

    public void updateStock(Long productId, int newStock) {
        Product product = getById(productId);
        product.setStock(Math.max(0, newStock));
        productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public void addCategory(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Kategori adı boş olamaz.");
        }
        if (categoryRepository.findByNameIgnoreCase(name.trim()).isPresent()) {
            throw new IllegalArgumentException("Bu kategori zaten mevcut.");
        }
        Category c = new Category();
        c.setName(name.trim());
        categoryRepository.save(c);
    }

    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }
}