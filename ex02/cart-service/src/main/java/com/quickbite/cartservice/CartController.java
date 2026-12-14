package com.quickbite.cartservice;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CartController {

    @GetMapping("/api/cart/ping")
    public Map<String, String> ping() {
        return Map.of("service", "cart-service", "status", "UP");
    }
}
