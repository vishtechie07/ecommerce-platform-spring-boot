package com.ecommerce.platform.controller;

import com.ecommerce.platform.dto.CartResponse;
import com.ecommerce.platform.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class CartController {
    
    private final CartService cartService;
    
    @GetMapping
    public ResponseEntity<CartResponse> getUserCart(@RequestParam String username) {
        log.info("Getting cart for user: {}", username);
        try {
            CartResponse cart = cartService.getUserCart(username);
            log.info("Returning cart with {} items for user: {}", cart.getItemCount(), username);
            return ResponseEntity.ok(cart);
        } catch (Exception e) {
            log.error("Error getting cart for user: {}", username, e);
            return ResponseEntity.ok(cartService.getUserCart(username));
        }
    }
    
    @PostMapping
    public ResponseEntity<CartResponse> addItemToCart(@RequestBody Map<String, Object> request) {
        try {
            String username = (String) request.get("username");
            Long productId = Long.valueOf(request.get("productId").toString());
            Integer quantity = Integer.valueOf(request.get("quantity").toString());
            
            log.info("Adding item to cart: username={}, productId={}, quantity={}", username, productId, quantity);
            
            CartResponse cart = cartService.addItemToCart(username, productId, quantity);
            log.info("Successfully added item to cart for user: {}, cart now has {} items", username, cart.getItemCount());
            
            return ResponseEntity.ok(cart);
        } catch (Exception e) {
            log.error("Error adding item to cart: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeItemFromCart(@PathVariable Long productId, @RequestParam String username) {
        try {
            log.info("Removing item from cart: username={}, productId={}", username, productId);
            cartService.removeItemFromCart(username, productId);
            log.info("Successfully removed item from cart for user: {}", username);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error removing item from cart: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(@RequestParam String username) {
        try {
            log.info("Clearing cart for user: {}", username);
            cartService.clearCart(username);
            log.info("Successfully cleared cart for user: {}", username);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error clearing cart: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }
}
