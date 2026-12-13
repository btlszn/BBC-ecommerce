package com.klu.ecommerce.config;

import com.klu.ecommerce.model.Admin;
import com.klu.ecommerce.model.Category;
import com.klu.ecommerce.model.Customer;
import com.klu.ecommerce.model.Product;
import com.klu.ecommerce.repository.CategoryRepository;
import com.klu.ecommerce.repository.ProductRepository;
import com.klu.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            for (String catName : List.of("Elektronik", "Aksesuar", "Giyim & Çanta", "Yaşam")) {
                Category c = new Category();
                c.setName(catName);
                categoryRepository.save(c);
            }
        }

        if (userRepository.count() == 0) {
            Admin admin = new Admin();
            admin.setFullName("Sistem Yöneticisi");
            admin.setEmail("admin@klu.edu.tr");
            admin.setPassword("1234");
            admin.setDepartment("E-Ticaret Operasyon");

            Customer customer = new Customer();
            customer.setFullName("Bennu Dal");
            customer.setEmail("bennu@klu.edu.tr");
            customer.setPassword("1234");
            customer.setShippingAddress("Kayalı Kampüsü, Merkez / Kırklareli");
            customer.setPhone("0555 123 45 67");

            userRepository.saveAll(List.of(admin, customer));
        }

        if (productRepository.count() == 0) {
            Product p1 = createProduct("MacBook Pro 14 M5", "16 GB RAM, 1 TB SSD, Space Black", 74999.0, 8, "Elektronik",
                    "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=600");
            Product p2 = createProduct("Kablosuz Kulaklık Studio", "Aktif gürültü engelleme, 24 saat pil ömrü", 3499.0, 15, "Elektronik",
                    "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600");
            Product p3 = createProduct("Akıllı Saat Active 5", "Nabız takibi, suya dayanıklı kasa", 1899.0, 20, "Aksesuar",
                    "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600");
            Product p4 = createProduct("Mekanik Klavye RGB", "Kompakt tasarım, sessiz switch", 2250.0, 12, "Elektronik",
                    "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=600");
            Product p5 = createProduct("Minimalist Sırt Çantası", "15 inç laptop bölmeli, su geçirmez kumaş", 890.0, 25, "Giyim & Çanta",
                    "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=600");
            Product p6 = createProduct("Termos Kahve Bardağı 500ml", "Çift katmanlı paslanmaz çelik, 12 saat sıcak tutar", 450.0, 30, "Yaşam",
                    "https://images.unsplash.com/photo-1514228742587-6b1558fcca3d?w=600");

            productRepository.saveAll(List.of(p1, p2, p3, p4, p5, p6));
        } else {
            List<Product> existing = productRepository.findAll();
            for (Product p : existing) {
                if (!p.isActive() && p.getStock() > 0) {
                    p.setActive(true);
                    productRepository.save(p);
                }
            }
        }
    }

    private Product createProduct(String name, String desc, double price, int stock, String category, String imageUrl) {
        Product p = new Product();
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(price);
        p.setStock(stock);
        p.setCategory(category);
        p.setImageUrl(imageUrl);
        p.setActive(true);
        return p;
    }
}