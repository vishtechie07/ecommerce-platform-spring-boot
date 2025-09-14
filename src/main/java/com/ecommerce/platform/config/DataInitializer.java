package com.ecommerce.platform.config;

import com.ecommerce.platform.entity.Product;
import com.ecommerce.platform.entity.User;
import com.ecommerce.platform.repository.ProductRepository;
import com.ecommerce.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Initializes the database with sample data on application startup.
 * Creates default admin user and sample products for development/testing.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        log.info("Starting database initialization...");
        
        try {
            initializeDefaultUser();
            initializeSampleProducts();
            log.info("Database initialization completed successfully");
        } catch (Exception e) {
            log.error("Failed to initialize database: {}", e.getMessage(), e);
        }
    }
    
    private void initializeDefaultUser() {
        if (userRepository.findByUsername("admin").isEmpty()) {
            User adminUser = User.builder()
                .username("admin")
                .email("admin@shophub.com")
                .firstName("Admin")
                .lastName("User")
                .password(passwordEncoder.encode("admin123"))
                .build();
            
            userRepository.save(adminUser);
            log.info("Default admin user created successfully");
        } else {
            log.debug("Admin user already exists, skipping creation");
        }
    }
    
    private void initializeSampleProducts() {
        if (productRepository.count() > 0) {
            log.debug("Products already exist, skipping initialization");
            return;
        }
        
        List<Product> products = buildSampleProducts();
        productRepository.saveAll(products);
        log.info("Created {} sample products", products.size());
    }
    
    private List<Product> buildSampleProducts() {
        return List.of(
            buildProduct("Wireless Bluetooth Headphones", 
                "Premium wireless headphones with active noise cancellation and extended battery life", 
                new BigDecimal("89.99"), "Electronics", 
                "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400", 50),
            
            buildProduct("Portable Bluetooth Speaker", 
                "Waterproof portable speaker with 360-degree sound and long battery life", 
                new BigDecimal("69.99"), "Electronics", 
                "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400", 45),
            
            buildProduct("Smart Fitness Watch", 
                "Advanced fitness tracker with heart rate monitoring and GPS tracking", 
                new BigDecimal("199.99"), "Electronics", 
                "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400", 30),
            
            buildProduct("Wireless Earbuds", 
                "True wireless earbuds with active noise cancellation technology", 
                new BigDecimal("129.99"), "Electronics", 
                "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=400", 60),
            
            buildProduct("Laptop Stand", 
                "Adjustable aluminum laptop stand for improved ergonomics", 
                new BigDecimal("49.99"), "Electronics", 
                "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=400", 25),
            
            buildProduct("Gaming Mouse", 
                "High-precision gaming mouse with customizable RGB lighting", 
                new BigDecimal("79.99"), "Electronics", 
                "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=400", 40),
            
            buildProduct("Mechanical Keyboard", 
                "Premium mechanical keyboard with Cherry MX switches", 
                new BigDecimal("149.99"), "Electronics", 
                "https://images.unsplash.com/photo-1541140532154-b024d705b90a?w=400", 35),
            
            buildProduct("USB-C Hub", 
                "7-in-1 USB-C hub with HDMI, USB, and SD card slots", 
                new BigDecimal("39.99"), "Electronics", 
                "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400", 55),
            
            buildProduct("Wireless Charger", 
                "Fast wireless charging pad compatible with most smartphones", 
                new BigDecimal("29.99"), "Electronics", 
                "https://images.unsplash.com/photo-1586953208448-b95a79798f07?w=400", 70),
            
            buildProduct("Bluetooth Keyboard", 
                "Slim wireless keyboard for tablets and smartphones", 
                new BigDecimal("59.99"), "Electronics", 
                "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400", 30),
            
            buildProduct("Premium Cotton T-Shirt", 
                "Comfortable 100% cotton t-shirt available in multiple colors", 
                new BigDecimal("24.99"), "Clothing", 
                "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400", 100),
            
            buildProduct("Classic Denim Jeans", 
                "Timeless blue denim jeans with perfect fit and durability", 
                new BigDecimal("59.99"), "Clothing", 
                "https://images.unsplash.com/photo-1542272604-787c3835535d?w=400", 75),
            
            buildProduct("Warm Hooded Sweatshirt", 
                "Cozy hooded sweatshirt perfect for cold weather", 
                new BigDecimal("44.99"), "Clothing", 
                "https://images.unsplash.com/photo-1556821840-3a63f95609a7?w=400", 60),
            
            buildProduct("Performance Running Shoes", 
                "Lightweight running shoes with superior cushioning", 
                new BigDecimal("89.99"), "Sports", 
                "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400", 45),
            
            buildProduct("Non-Slip Yoga Mat", 
                "Premium non-slip yoga mat for home and studio workouts", 
                new BigDecimal("34.99"), "Sports", 
                "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?w=400", 80),
            
            buildProduct("Adjustable Dumbbells Set", 
                "Versatile dumbbells set for strength training and muscle building", 
                new BigDecimal("129.99"), "Sports", 
                "https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?w=400", 25),
            
            buildProduct("Programmable Coffee Maker", 
                "Smart coffee maker with thermal carafe and programmable settings", 
                new BigDecimal("79.99"), "Home & Garden", 
                "https://images.unsplash.com/photo-1517668808822-9ebb02f2a0e6?w=400", 40),
            
            buildProduct("Professional Hair Dryer", 
                "High-performance hair dryer with multiple heat and speed settings", 
                new BigDecimal("64.99"), "Beauty & Health", 
                "https://images.unsplash.com/photo-1522338140269-f46f5913618a?w=400", 35),
            
            buildProduct("Complete Skincare Set", 
                "Comprehensive skincare collection for daily beauty routine", 
                new BigDecimal("89.99"), "Beauty & Health", 
                "https://images.unsplash.com/photo-1556228720-195a672e8a03?w=400", 50),
            
            buildProduct("Bestselling Novel Collection", 
                "Curated collection of bestselling novels across various genres", 
                new BigDecimal("19.99"), "Books", 
                "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=400", 200)
        );
    }

    private Product buildProduct(String name, String description, BigDecimal price, 
                               String category, String imageUrl, int stockQuantity) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setCategory(category);
        product.setImageUrl(imageUrl);
        product.setStockQuantity(stockQuantity);
        return product;
    }
}
