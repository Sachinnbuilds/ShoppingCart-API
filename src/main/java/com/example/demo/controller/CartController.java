package com.example.demo.controller;
import com.example.demo.dto.CartResponse;
import com.example.demo.dto.CartItemResponse;
import com.example.demo.dto.CheckoutResponse;
import com.example.demo.model.Cart;
import com.example.demo.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/carts")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }
    @PostMapping("/{userId}/add")
    public ResponseEntity<CartResponse> addProductToCart(
            @PathVariable String userId,
            @RequestParam Long productId,
            @RequestParam Integer quantity) {

        // 1. Execute business logic and get raw entity
        Cart cart = cartService.addProductToCart(userId, productId, quantity);

        // 2. Map items list in-place
        List<CartItemResponse> itemResponses = cart.getItems().stream()
                .map(item -> new CartItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getProduct().getPrice(),
                        item.getQuantity(),
                        item.getTotalPrice()
                ))
                .collect(Collectors.toList());

        // 3. Calculate grand total in-place
        BigDecimal grandTotal = itemResponses.stream()
                .map(CartItemResponse::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 4. Return the wrapped response model
        return ResponseEntity.ok(new CartResponse(cart.getUserId(), itemResponses, grandTotal));
    }
    @GetMapping("/{userId}")
    public ResponseEntity<CartResponse> getCart(@PathVariable String userId) {
        // 1. Get raw entity
        Cart cart = cartService.getOrCreateCart(userId);

        // 2. Map items list in-place
        List<CartItemResponse> itemResponses = cart.getItems().stream()
                .map(item -> new CartItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getProduct().getPrice(),
                        item.getQuantity(),
                        item.getTotalPrice()
                ))
                .collect(Collectors.toList());

        // 3. Calculate grand total in-place
        BigDecimal grandTotal = itemResponses.stream()
                .map(CartItemResponse::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 4. Return the wrapped response model
        return ResponseEntity.ok(new CartResponse(cart.getUserId(), itemResponses, grandTotal));
    }
    // URL: POST http://localhost:8080/api/carts/user123/checkout

// ... inside CartController ...

    @PostMapping("/{userId}/checkout")
    public ResponseEntity<CheckoutResponse> checkout(@PathVariable String userId) {
        // 1. Run business logic to get total paid amount
        BigDecimal totalPaid = cartService.checkout(userId);

        // 2. Build the structural response model in-place
        CheckoutResponse response = new CheckoutResponse(
                "SUCCESS",
                "Order placed successfully.",
                totalPaid,
                LocalDateTime.now() // Captures current system date and time
        );

        // 3. Return response wrapped in ResponseEntity
        return ResponseEntity.ok(response);
    }
}