package com.ecommerce.platform.controller;

import com.ecommerce.platform.entity.Product;
import com.ecommerce.platform.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing product operations.
 * Provides endpoints for retrieving product information.
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ProductController {
    
    private final ProductService productService;
    
    /**
     * Retrieves all available products.
     * 
     * @return ResponseEntity containing list of products or empty list if none found
     */
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        try {
            List<Product> products = productService.getAllProducts();
            log.debug("Retrieved {} products", products.size());
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            log.error("Error retrieving products: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Retrieves a specific product by its ID.
     * 
     * @param id the product ID
     * @return ResponseEntity containing the product or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        try {
            if (id == null || id <= 0) {
                log.warn("Invalid product ID requested: {}", id);
                return ResponseEntity.badRequest().build();
            }
            
            Product product = productService.getProductById(id);
            if (product == null) {
                log.debug("Product not found with ID: {}", id);
                return ResponseEntity.notFound().build();
            }
            
            log.debug("Retrieved product: {}", product.getName());
            return ResponseEntity.ok(product);
        } catch (Exception e) {
            log.error("Error retrieving product with ID {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
