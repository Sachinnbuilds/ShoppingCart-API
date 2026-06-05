package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CheckoutResponse {
    private String status;
    private String message;
    private BigDecimal totalAmountPaid;
    private LocalDateTime timestamp;

    public CheckoutResponse(String status, String message, BigDecimal totalAmountPaid, LocalDateTime timestamp) {
        this.status = status;
        this.message = message;
        this.totalAmountPaid = totalAmountPaid;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public BigDecimal getTotalAmountPaid() { return totalAmountPaid; }
    public void setTotalAmountPaid(BigDecimal totalAmountPaid) { this.totalAmountPaid = totalAmountPaid; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}