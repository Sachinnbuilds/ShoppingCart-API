package com.example.demo.model;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // For now, we will just use a simple String or Long for the userId since we don't have authentication
    private String userId;
    // CascadeType.ALL means if we delete/update a Cart, its items are automatically updated/deleted too
    // orphanRemoval = true means if an item is removed from this list, it gets deleted from the database
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "cart_id") // Creates a foreign key column in the cart_item table
    private List<CartItem> items = new ArrayList<>();


    // Standard Boilerplate: Constructors
    public Cart() {}
    public Cart(String userId) {
        this.userId = userId;
    }
    // Standard Boilerplate: Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }
}