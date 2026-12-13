package com.klu.ecommerce.controller;

import com.klu.ecommerce.model.*;
import com.klu.ecommerce.pattern.NotificationObserver;
import com.klu.ecommerce.pattern.SystemConfigManager;
import com.klu.ecommerce.service.*;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class WebController {

    private final AuthService authService;
    private final ProductService productService;
    private final CartService cartService;
    private final OrderService orderService;
    private final NotificationObserver notificationObserver;

    @GetMapping("/")
    public String home(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser != null) {
            return "redirect:" + currentUser.getDashboardPath();
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("config", SystemConfigManager.getInstance());
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String email, @RequestParam String password,
                          HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            User user = authService.authenticate(email, password);
            session.setAttribute("currentUser", user);
            return "redirect:" + user.getDashboardPath();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/login";
        }
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("config", SystemConfigManager.getInstance());
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String fullName, @RequestParam String email,
                             @RequestParam String password, @RequestParam String shippingAddress,
                             @RequestParam String phone, RedirectAttributes redirectAttributes) {
        try {
            authService.registerCustomer(fullName, email, password, shippingAddress, phone);
            redirectAttributes.addFlashAttribute("success", "Kayıt başarılı! Giriş yapabilirsiniz.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // --- MÜŞTERİ PROFİL, MAĞAZA, SEPET VE SİPARİŞLER ---

    @GetMapping("/profile")
    public String profilePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (!(user instanceof Customer customer)) {
            return "redirect:/login";
        }
        model.addAttribute("customer", customer);
        model.addAttribute("config", SystemConfigManager.getInstance());
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam String fullName, @RequestParam String phone,
                                @RequestParam String shippingAddress, HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("currentUser");
        if (!(user instanceof Customer customer)) {
            return "redirect:/login";
        }
        try {
            Customer updated = authService.updateCustomerProfile(customer.getId(), fullName, phone, shippingAddress);
            session.setAttribute("currentUser", updated);
            redirectAttributes.addFlashAttribute("success", "Profil bilgileriniz güncellendi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }

    @GetMapping("/shop")
    public String shopPage(@RequestParam(required = false) String keyword,
                           @RequestParam(required = false) String category,
                           @RequestParam(required = false) Double minPrice,
                           @RequestParam(required = false) Double maxPrice,
                           HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (!(user instanceof Customer customer)) {
            return "redirect:/login";
        }

        List<CartItem> cart = cartService.getCustomerCart(customer);
        int cartCount = cart.stream().mapToInt(CartItem::getQuantity).sum();

        model.addAttribute("customer", customer);
        model.addAttribute("config", SystemConfigManager.getInstance());
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("products", productService.searchCustomerProducts(keyword, category, minPrice, maxPrice));
        model.addAttribute("cartCount", cartCount);
        model.addAttribute("selectedCategory", category == null ? "ALL" : category);
        model.addAttribute("keyword", keyword);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        return "shop";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long productId, @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("currentUser");
        if (!(user instanceof Customer customer)) {
            return "redirect:/login";
        }

        try {
            cartService.addToCart(customer, productId, quantity);
            redirectAttributes.addFlashAttribute("success", "Ürün sepete eklendi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/shop";
    }

    @GetMapping("/cart")
    public String cartPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (!(user instanceof Customer customer)) {
            return "redirect:/login";
        }

        List<CartItem> items = cartService.getCustomerCart(customer);
        double subtotal = cartService.calculateCartSubtotal(items);

        model.addAttribute("customer", customer);
        model.addAttribute("config", SystemConfigManager.getInstance());
        model.addAttribute("cartItems", items);
        model.addAttribute("subtotal", subtotal);
        return "cart";
    }

    @PostMapping("/cart/update")
    public String updateCartQuantity(@RequestParam Long cartItemId, @RequestParam int quantity,
                                     HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("currentUser");
        if (!(user instanceof Customer customer)) {
            return "redirect:/login";
        }
        try {
            cartService.updateQuantity(cartItemId, customer, quantity);
            redirectAttributes.addFlashAttribute("success", "Sepet adedi güncellendi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove/{id}")
    public String removeCartItem(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("currentUser");
        if (!(user instanceof Customer customer)) {
            return "redirect:/login";
        }
        try {
            cartService.removeFromCart(id, customer);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/orders/place")
    public String placeOrder(@RequestParam String paymentType,
                             @RequestParam String shippingType,
                             @RequestParam(required = false) String customAddress,
                             HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("currentUser");
        if (!(user instanceof Customer customer)) {
            return "redirect:/login";
        }

        try {
            String receipt = orderService.placeOrder(customer, paymentType, shippingType, customAddress);
            redirectAttributes.addFlashAttribute("success", "Siparişiniz oluşturuldu! " + receipt);
            return "redirect:/orders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cart";
        }
    }

    @GetMapping("/orders")
    public String customerOrders(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (!(user instanceof Customer customer)) {
            return "redirect:/login";
        }

        model.addAttribute("customer", customer);
        model.addAttribute("config", SystemConfigManager.getInstance());
        model.addAttribute("orders", orderService.getCustomerOrders(customer));
        return "orders";
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancelOrderByCustomer(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("currentUser");
        if (!(user instanceof Customer customer)) {
            return "redirect:/login";
        }
        try {
            orderService.cancelCustomerOrder(id, customer);
            redirectAttributes.addFlashAttribute("success", "Sipariş iptal edildi ve stok geri yüklendi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders";
    }

    // --- YÖNETİCİ EKRANLARI ---

    @GetMapping("/admin")
    public String adminDashboard(@RequestParam(required = false) String prodKeyword,
                                 @RequestParam(required = false) String prodCategory,
                                 @RequestParam(required = false) String orderCustomer,
                                 @RequestParam(required = false) String orderStatus,
                                 @RequestParam(required = false) String orderDate,
                                 HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (!(user instanceof Admin admin)) {
            return "redirect:/login";
        }

        model.addAttribute("admin", admin);
        model.addAttribute("config", SystemConfigManager.getInstance());
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("products", productService.searchAdminProducts(prodKeyword, prodCategory));
        model.addAttribute("orders", orderService.filterOrders(orderCustomer, orderStatus, orderDate));
        model.addAttribute("statuses", orderService.getAllStatuses());
        model.addAttribute("logs", notificationObserver.getRecentLogs());
        model.addAttribute("prodKeyword", prodKeyword);
        model.addAttribute("prodCategory", prodCategory == null ? "ALL" : prodCategory);
        model.addAttribute("orderCustomer", orderCustomer);
        model.addAttribute("orderStatus", orderStatus == null ? "ALL" : orderStatus);
        model.addAttribute("orderDate", orderDate);
        return "admin";
    }

    @PostMapping("/admin/categories/add")
    public String addCategory(@RequestParam String name, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!(session.getAttribute("currentUser") instanceof Admin)) {
            return "redirect:/login";
        }
        try {
            productService.addCategory(name);
            redirectAttributes.addFlashAttribute("success", "Kategori eklendi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!(session.getAttribute("currentUser") instanceof Admin)) {
            return "redirect:/login";
        }
        productService.deleteCategory(id);
        redirectAttributes.addFlashAttribute("success", "Kategori silindi.");
        return "redirect:/admin";
    }

    @PostMapping("/admin/products/add")
    public String addProduct(@RequestParam String name, @RequestParam String description,
                             @RequestParam double price, @RequestParam int stock,
                             @RequestParam String category, @RequestParam(required = false) String imageUrl,
                             @RequestParam(defaultValue = "true") boolean active,
                             HttpSession session, RedirectAttributes redirectAttributes) {
        if (!(session.getAttribute("currentUser") instanceof Admin)) {
            return "redirect:/login";
        }

        Product p = new Product();
        p.setName(name);
        p.setDescription(description);
        p.setPrice(price);
        p.setStock(stock);
        p.setCategory(category);
        p.setImageUrl(imageUrl);
        p.setActive(active);
        productService.saveProduct(p);

        redirectAttributes.addFlashAttribute("success", "Yeni ürün kataloğa eklendi.");
        return "redirect:/admin";
    }

    @PostMapping("/admin/products/{id}/edit")
    public String editProduct(@PathVariable Long id, @RequestParam String name, @RequestParam String description,
                              @RequestParam double price, @RequestParam int stock, @RequestParam String category,
                              @RequestParam(defaultValue = "false") boolean active,
                              HttpSession session, RedirectAttributes redirectAttributes) {
        if (!(session.getAttribute("currentUser") instanceof Admin)) {
            return "redirect:/login";
        }
        try {
            productService.updateProduct(id, name, description, price, stock, category, active);
            redirectAttributes.addFlashAttribute("success", "Ürün bilgileri güncellendi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/products/{id}/toggle-active")
    public String toggleProductActive(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!(session.getAttribute("currentUser") instanceof Admin)) {
            return "redirect:/login";
        }
        productService.toggleActive(id);
        redirectAttributes.addFlashAttribute("success", "Ürün aktif/pasif durumu değiştirildi.");
        return "redirect:/admin";
    }

    @PostMapping("/admin/products/{id}/stock")
    public String updateProductStock(@PathVariable Long id, @RequestParam int stock,
                                     HttpSession session, RedirectAttributes redirectAttributes) {
        if (!(session.getAttribute("currentUser") instanceof Admin)) {
            return "redirect:/login";
        }
        productService.updateStock(id, stock);
        redirectAttributes.addFlashAttribute("success", "Ürün stoğu güncellendi.");
        return "redirect:/admin";
    }

    @PostMapping("/admin/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!(session.getAttribute("currentUser") instanceof Admin)) {
            return "redirect:/login";
        }
        productService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("success", "Ürün silindi.");
        return "redirect:/admin";
    }

    @PostMapping("/admin/orders/{id}/state")
    public String updateOrderState(@PathVariable Long id, @RequestParam String action,
                                   HttpSession session, RedirectAttributes redirectAttributes) {
        if (!(session.getAttribute("currentUser") instanceof Admin)) {
            return "redirect:/login";
        }
        try {
            orderService.changeOrderState(id, action);
            redirectAttributes.addFlashAttribute("success", "Sipariş durumu güncellendi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }
}