package com.btvn.ss5ex3.controller;

import com.btvn.ss5ex3.model.entity.Product;
import com.btvn.ss5ex3.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/products")
public class ProductController {
    @Autowired
    private ProductRepository productRepository;

    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        Optional<Product> product = productRepository.findById(id);
        return product.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        Product savedProduct = productRepository.save(product);
        return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
    }

    // ss4
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateFull(@PathVariable Long id, @Valid @RequestBody Product productDetails) {

        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        productDetails.setId(id);
        Product updatedProduct = productRepository.save(productDetails);
        return ResponseEntity.ok(updatedProduct);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Product> updatePartial(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        return productRepository.findById(id).map(product -> {

            if (updates.containsKey("name")) {
                String name = (String) updates.get("name");
                if (name == null || name.trim().isEmpty()) {
                    return ResponseEntity.badRequest().<Product>build();
                }
                product.setName(name);
            }

            if (updates.containsKey("price")) {
                Object priceObj = updates.get("price");
                if (priceObj != null) {
                    Double price = Double.valueOf(priceObj.toString());
                    if (price <= 0) {
                        return ResponseEntity.badRequest().<Product>build();
                    }
                    product.setPrice(price);
                }
            }

            Product savedProduct = productRepository.save(product);
            return ResponseEntity.ok(savedProduct);

        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
