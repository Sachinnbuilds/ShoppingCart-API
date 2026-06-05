package com.example.demo.service;
import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductService {
    // Dependency Injection: Spring will automatically provide the repository instance
    private final ProductRepository productRepository;
    // Constructor injection is the recommended way to wire up dependencies
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    // 1. Add a new product
    public Product addProduct(Product product) {
        return productRepository.save(product);
    }
    // 2. Retrieve all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    // 3. Retrieve product by ID (With Exception Handling)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }
}
