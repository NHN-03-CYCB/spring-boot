package com.example.ecommerce.controller;

import com.example.ecommerce.dto.ProductFavoriteStatDTO;
import com.example.ecommerce.dto.ProductRequestDTO;
import com.example.ecommerce.dto.ProductResponseDTO;
import com.example.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // === ENDPOINTS CÔNG KHAI (USER) ===

    @GetMapping("/products")
    public ResponseEntity<Page<ProductResponseDTO>> getAllProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false, defaultValue = "newest") String sortBy,
            Pageable pageable) {
        return ResponseEntity.ok(productService.getAllProducts(keyword, categoryId, sortBy, pageable));
    }

    // ✅ ĐƯA ENDPOINT TĨNH NÀY LÊN TRÊN ENDPOINT ĐỘNG "/{id}"
    @GetMapping("/products/featured")
    public ResponseEntity<List<ProductResponseDTO>> getFeaturedProducts(@RequestParam(defaultValue = "8") int limit) {
        return ResponseEntity.ok(productService.getFeaturedProducts(limit));
    }

    @GetMapping("/products/category/{categoryId}")
    public ResponseEntity<Page<ProductResponseDTO>> getProductsByCategory(@PathVariable Long categoryId, Pageable pageable) {
        return ResponseEntity.ok(productService.getProductsByCategory(categoryId, pageable));
    }

    // ✅ ĐẶT ENDPOINT ĐỘNG "/{id}" Ở DƯỚI CÁC ENDPOINT TĨNH CÓ CẤU TRÚC TƯƠNG TỰ
    @GetMapping("/products/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }


    // === ENDPOINTS BẢO MẬT (ADMIN) ===

    @PostMapping("/admin/products")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponseDTO> createProduct(@Valid @RequestBody ProductRequestDTO requestDTO) {
        return new ResponseEntity<>(productService.createProduct(requestDTO), HttpStatus.CREATED);
    }

    @PutMapping("/admin/products/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponseDTO> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequestDTO requestDTO) {
        return ResponseEntity.ok(productService.updateProduct(id, requestDTO));
    }

    @DeleteMapping("/admin/products/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/admin/products/reviews")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProductResponseDTO>> getAllProductsForReview() {
        return ResponseEntity.ok(productService.getAllProductsForReview());
    }

    @GetMapping("/admin/products/favorites")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProductFavoriteStatDTO>> getProductFavoriteStats() {
        return ResponseEntity.ok(productService.getProductFavoriteStats());
    }
}