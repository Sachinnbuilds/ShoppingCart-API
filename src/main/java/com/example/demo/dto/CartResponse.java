package com.example.demo.dto;
import java.math.BigDecimal;
import java.util.List;

public class CartResponse {
    private String userId;
    private List<CartItemResponse> items;
    private BigDecimal grandTotal;

    public CartResponse(String userId, List<CartItemResponse> items, BigDecimal grandTotal) {
        this.userId = userId;
        this.items = items;
        this.grandTotal = grandTotal;
    }


    // Getters and Setters
    public String getUserId() { return userId; }
    public List<CartItemResponse> getItems() { return items; }
    public BigDecimal getGrandTotal() { return grandTotal; }
}