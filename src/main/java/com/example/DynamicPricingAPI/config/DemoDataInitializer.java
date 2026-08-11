package com.example.DynamicPricingAPI.config;

import com.example.DynamicPricingAPI.Repository.CategoryRepository;
import com.example.DynamicPricingAPI.Repository.ProductRepository;
import com.example.DynamicPricingAPI.Repository.UserRepository;
import com.example.DynamicPricingAPI.model.Category;
import com.example.DynamicPricingAPI.model.Product;
import com.example.DynamicPricingAPI.model.User;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile({"demo", "portfolio"})
public class DemoDataInitializer {

    @Bean
    CommandLineRunner seedDemoData(UserRepository userRepository,
                                   CategoryRepository categoryRepository,
                                   ProductRepository productRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            userRepository.findByEmail("demo@eghosa.dev").orElseGet(() -> {
                User demoUser = new User();
                demoUser.setEmail("demo@eghosa.dev");
                demoUser.setPassword(passwordEncoder.encode("Demo123!"));
                demoUser.setName("Demo Shopper");
                demoUser.setPhoneNumber("+44 20 7946 0958");
                demoUser.setAddress("123 Demo Street, London");
                demoUser.setRole(User.Role.USER);
                return userRepository.save(demoUser);
            });

            Category electronics = category(categoryRepository, "Electronics", "Everyday technology and audio.");
            Category accessories = category(categoryRepository, "Accessories", "Practical essentials for your devices.");
            Category home = category(categoryRepository, "Home", "Useful products for comfortable living.");
            Category clothing = category(categoryRepository, "Clothing", "Casual wardrobe staples.");

            product(productRepository, electronics, "Wireless Noise-Cancelling Headphones", "Over-ear headphones with 30-hour battery life.", 129.99, 18, "https://images.unsplash.com/photo-1505740420928-5e560c06d30e");
            product(productRepository, electronics, "Compact Bluetooth Speaker", "Portable speaker with rich sound and USB-C charging.", 49.99, 35, "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1");
            product(productRepository, electronics, "USB-C Fast Charger", "30W wall charger for phones, tablets, and accessories.", 24.99, 60, "https://images.unsplash.com/photo-1583863788434-e58a36330cf0");
            product(productRepository, accessories, "Laptop Stand", "Adjustable aluminium stand for ergonomic desk setups.", 39.99, 25, "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46");
            product(productRepository, accessories, "Mechanical Keyboard", "Compact mechanical keyboard with tactile switches.", 89.99, 14, "https://images.unsplash.com/photo-1587829741301-dc798b83add3");
            product(productRepository, accessories, "Everyday Backpack", "Water-resistant 20-litre backpack with laptop sleeve.", 54.99, 22, "https://images.unsplash.com/photo-1553062407-98eeb64c6a62");
            product(productRepository, home, "Ceramic Pour-Over Set", "Minimal ceramic dripper and mug for a slower morning coffee.", 34.99, 20, "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085");
            product(productRepository, home, "Linen Throw Blanket", "Soft woven blanket for the sofa or bedroom.", 44.99, 16, "https://images.unsplash.com/photo-1583845112203-454c6f0e3e6a");
            product(productRepository, clothing, "Organic Cotton T-Shirt", "Classic-fit crew-neck T-shirt in organic cotton.", 22.99, 45, "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab");
            product(productRepository, clothing, "Lightweight Zip Hoodie", "Layering hoodie with a brushed interior and front pockets.", 59.99, 19, "https://images.unsplash.com/photo-1556821840-3a63f95609a7");
        };
    }

    private Category category(CategoryRepository repository, String name, String description) {
        return repository.findByName(name).orElseGet(() -> repository.save(new Category(name, description)));
    }

    private void product(ProductRepository repository, Category category, String name, String description,
                         double basePrice, int stock, String imageUrl) {
        if (repository.findByName(name).isEmpty()) {
            repository.save(new Product(null, name, description, basePrice, stock, category, imageUrl));
        }
    }
}
