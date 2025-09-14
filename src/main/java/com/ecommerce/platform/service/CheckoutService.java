package com.ecommerce.platform.service;

import com.ecommerce.platform.dto.CartResponse;
import com.ecommerce.platform.entity.User;
import com.ecommerce.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class CheckoutService {
    
    private final CartService cartService;
    private final UserRepository userRepository;
    
    @Transactional
    public String processCheckout(String username, String shippingAddress, String billingAddress, String paymentMethod) {
        log.info("Processing checkout for user: {}", username);
        
        // Get user cart
        CartResponse cart = cartService.getUserCart(username);
        if (cart == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }
        
        // Simulate payment processing
        boolean paymentSuccess = processMockPayment(cart.getTotal());
        
        if (!paymentSuccess) {
            throw new RuntimeException("Payment failed");
        }
        
        // Generate order number
        String orderNumber = "ORD-" + System.currentTimeMillis();
        
        // Clear cart after successful checkout
        cartService.clearCart(username);
        
        log.info("Checkout completed successfully for user: {}, order: {}", username, orderNumber);
        
        return orderNumber;
    }
    
    private boolean processMockPayment(BigDecimal amount) {
        log.info("Processing mock payment for amount: {}", amount);
        
        // Simulate payment processing delay
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Simulate 95% success rate
        double random = Math.random();
        boolean success = random < 0.95;
        
        log.info("Mock payment result: {}", success ? "SUCCESS" : "FAILED");
        
        return success;
    }
}
