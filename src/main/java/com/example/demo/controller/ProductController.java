package com.example.demo.controller;
import com.example.demo.model.Product;
import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products") // The base URL for all endpoints in this class
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@RequestBody ProductRequest productRequest) {
        // 1. Map Request DTO -> Entity
        Product productEntity = new Product(
                productRequest.getName(),
                productRequest.getPrice(),
                productRequest.getStockQuantity()
        );

        // 2. Save via Service Layer
        Product savedProduct = productService.addProduct(productEntity);

        // 3. Map Saved Entity -> Response DTO
        ProductResponse productResponse = new ProductResponse(
                savedProduct.getId(),
                savedProduct.getName(),
                savedProduct.getPrice(),
                savedProduct.getStockQuantity()
        );

        // 4. Return the clean Response Model!
        return ResponseEntity.ok(productResponse);
    }

    // 2. GET: Get all products (URL: GET http://localhost:8080/api/products)

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        List<Product> products = productService.getAllProducts();

        // Map the list of entities to a list of response DTOs
        List<ProductResponse> responseList = products.stream()
                .map(product -> new ProductResponse(
                        product.getId(),
                        product.getName(),
                        product.getPrice(),
                        product.getStockQuantity()
                ))
                .collect(java.util.stream.Collectors.toList());

        return ResponseEntity.ok(responseList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);

        ProductResponse response = new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStockQuantity()
        );

        return ResponseEntity.ok(response);
    }

}