package com.ecommerce.platform.controller;

import com.ecommerce.platform.service.CheckoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CheckoutController {
    
    private final CheckoutService checkoutService;
    
    @PostMapping
    public ResponseEntity<Map<String, String>> processCheckout(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            String shippingAddress = request.get("shippingAddress");
            String billingAddress = request.get("billingAddress");
            String paymentMethod = request.get("paymentMethod");
            
            String orderNumber = checkoutService.processCheckout(username, shippingAddress, billingAddress, paymentMethod);
            
            return ResponseEntity.ok(Map.of("orderNumber", orderNumber, "status", "success"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
