package com.ecommerce.platform.service;

import com.ecommerce.platform.dto.CartResponse;
import com.ecommerce.platform.entity.Cart;
import com.ecommerce.platform.entity.CartItem;
import com.ecommerce.platform.entity.Product;
import com.ecommerce.platform.entity.User;
import com.ecommerce.platform.repository.CartItemRepository;
import com.ecommerce.platform.repository.CartRepository;
import com.ecommerce.platform.repository.ProductRepository;
import com.ecommerce.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {
    
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    
    public CartResponse getUserCart(String username) {
        try {
            log.info("Getting cart for user: {}", username);
            
            // First check if user exists
            User user = userRepository.findByUsername(username)
                    .orElse(null);
            
            if (user == null) {
                log.warn("User not found: {}", username);
                return createEmptyCartResponse(username);
            }
            
            Cart cart = cartRepository.findByUser(user).orElse(null);
            
            if (cart != null) {
                log.info("Found cart with {} items for user: {}", cart.getItems().size(), username);
                return convertToCartResponse(cart, username);
            }
            
            log.info("No cart found for user: {}, returning empty cart", username);
            return createEmptyCartResponse(username);
            
        } catch (Exception e) {
            log.error("Error getting cart for user: {}", username, e);
            return createEmptyCartResponse(username);
        }
    }
    
    @Transactional
    public CartResponse addItemToCart(String username, Long productId, Integer quantity) {
        try {
            log.info("Adding item to cart: username={}, productId={}, quantity={}", username, productId, quantity);
            
            // Validate input parameters
            if (username == null || username.trim().isEmpty()) {
                throw new RuntimeException("Username cannot be null or empty");
            }
            if (productId == null || productId <= 0) {
                throw new RuntimeException("Invalid product ID: " + productId);
            }
            if (quantity == null || quantity <= 0) {
                throw new RuntimeException("Invalid quantity: " + quantity);
            }
            
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found: " + username));
            
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found: " + productId));
            
            log.info("Found user: {} (ID: {}), product: {} (ID: {})", user.getUsername(), user.getId(), product.getName(), product.getId());
            
            // Find existing cart or create new one
            Cart cart = cartRepository.findByUser(user).orElse(null);
            
            if (cart == null) {
                log.info("Creating new cart for user: {}", username);
                cart = new Cart();
                cart.setUser(user);
                cart = cartRepository.save(cart);
                log.info("Created cart with ID: {}", cart.getId());
            }
            
            log.info("Using cart ID: {} with {} items", cart.getId(), cart.getItems().size());
            
            // Check if item already exists in cart
            CartItem existingItem = null;
            for (CartItem item : cart.getItems()) {
                if (item.getProduct().getId().equals(productId)) {
                    existingItem = item;
                    break;
                }
            }
            
            if (existingItem != null) {
                log.info("Updating existing item quantity from {} to {}", existingItem.getQuantity(), existingItem.getQuantity() + quantity);
                existingItem.setQuantity(existingItem.getQuantity() + quantity);
                cartItemRepository.save(existingItem);
            } else {
                log.info("Creating new cart item");
                CartItem newItem = new CartItem();
                newItem.setCart(cart);
                newItem.setProduct(product);
                newItem.setQuantity(quantity);
                newItem.setPrice(product.getPrice());
                
                // Save the new cart item first
                newItem = cartItemRepository.save(newItem);
                cart.getItems().add(newItem);
            }
            
            // Save the cart to persist all changes
            Cart savedCart = cartRepository.save(cart);
            log.info("Successfully saved cart with {} items", savedCart.getItems().size());
            
            // Refresh the cart to ensure we have the latest data
            cartRepository.flush();
            savedCart = cartRepository.findById(savedCart.getId()).orElse(savedCart);
            
            return convertToCartResponse(savedCart, username);
            
        } catch (Exception e) {
            log.error("Error adding item to cart: username={}, productId={}, quantity={}", username, productId, quantity, e);
            throw new RuntimeException("Failed to add item to cart: " + e.getMessage(), e);
        }
    }
    
    @Transactional
    public void removeItemFromCart(String username, Long productId) {
        try {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Cart cart = cartRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Cart not found"));
            
            // Find and remove the cart item
            CartItem itemToRemove = null;
            for (CartItem item : cart.getItems()) {
                if (item.getProduct().getId().equals(productId)) {
                    itemToRemove = item;
                    break;
                }
            }
            
            if (itemToRemove != null) {
                cart.getItems().remove(itemToRemove);
                cartItemRepository.delete(itemToRemove);
                cartRepository.save(cart);
                log.info("Successfully removed item {} from cart for user: {}", productId, username);
            } else {
                log.warn("Item {} not found in cart for user: {}", productId, username);
            }
        } catch (Exception e) {
            log.error("Error removing item from cart", e);
            throw new RuntimeException("Failed to remove item from cart: " + e.getMessage(), e);
        }
    }
    
    @Transactional
    public void clearCart(String username) {
        try {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            cartRepository.findByUser(user)
                    .ifPresent(cart -> {
                        // Delete all cart items first
                        for (CartItem item : cart.getItems()) {
                            cartItemRepository.delete(item);
                        }
                        cart.clearItems();
                        cartRepository.save(cart);
                        log.info("Successfully cleared cart for user: {}", username);
                    });
        } catch (Exception e) {
            log.error("Error clearing cart", e);
            throw new RuntimeException("Failed to clear cart: " + e.getMessage(), e);
        }
    }
    
    private CartResponse convertToCartResponse(Cart cart, String username) {
        CartResponse response = new CartResponse();
        response.setId(cart.getId());
        response.setUsername(username);
        response.setItemCount(cart.getItemCount());
        response.setTotal(cart.getTotal());
        
        response.setItems(cart.getItems().stream()
                .map(this::convertToCartItemResponse)
                .collect(Collectors.toList()));
        
        return response;
    }
    
    private CartResponse.CartItemResponse convertToCartItemResponse(CartItem item) {
        CartResponse.CartItemResponse response = new CartResponse.CartItemResponse();
        response.setId(item.getId());
        response.setProductId(item.getProduct().getId());
        response.setProductName(item.getProduct().getName());
        response.setProductDescription(item.getProduct().getDescription());
        response.setProductImageUrl(item.getProduct().getImageUrl());
        response.setPrice(item.getPrice());
        response.setQuantity(item.getQuantity());
        response.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        return response;
    }
    
    private CartResponse createEmptyCartResponse(String username) {
        CartResponse response = new CartResponse();
        response.setUsername(username);
        response.setItems(List.of());
        response.setTotal(BigDecimal.ZERO);
        response.setItemCount(0);
        return response;
    }
}
