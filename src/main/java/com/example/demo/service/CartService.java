package com.example.demo.service;
import com.example.demo.model.Cart;
import com.example.demo.model.CartItem;
import com.example.demo.model.Product;
import com.example.demo.repository.CartRepository;
import com.example.demo.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    // Get a cart by userId, or automatically create a new one if it doesn't exist
    public Cart getOrCreateCart(String userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(new Cart(userId)));
    }

    // Add a product to the user's cart
    @Transactional
    public Cart addProductToCart(String userId, Long productId, Integer quantity) {
        // 1. Find the cart
        Cart cart = getOrCreateCart(userId);

        // 2. Find the product to ensure it exists
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // 3. Check if the product is already in the cart
        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            // Item exists, update quantity
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            // Item does not exist, add new CartItem
            CartItem newItem = new CartItem(product, quantity);
            cart.getItems().add(newItem);
        }
        // 4. Save the cart (CascadeType.ALL will save the items automatically!)
        return cartRepository.save(cart);
    }
    // View cart details
    public Cart getCart(String userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found for user: " + userId));
    }
    @Transactional
    public java.math.BigDecimal checkout(String userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found for user: " + userId));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cannot checkout an empty cart");
        }

        java.math.BigDecimal totalAmount = java.math.BigDecimal.ZERO;

        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            int purchasedQuantity = item.getQuantity();

            if (product.getStockQuantity() < purchasedQuantity) {
                throw new RuntimeException("Not enough stock for product: " + product.getName());
            }

            product.setStockQuantity(product.getStockQuantity() - purchasedQuantity);
            productRepository.save(product);

            totalAmount = totalAmount.add(item.getTotalPrice());
        }

        cart.getItems().clear();
        cartRepository.save(cart);

        // Return the raw total instead of a String text block
        return totalAmount;
    }
}