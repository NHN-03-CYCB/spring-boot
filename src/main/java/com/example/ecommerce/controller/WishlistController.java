package com.example.ecommerce.controller;

import com.example.ecommerce.dto.ProductResponseDTO;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    public ResponseEntity<Set<ProductResponseDTO>> getWishlist(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(wishlistService.getWishlist(user));
    }

    @GetMapping("/ids")
    public ResponseEntity<Set<Long>> getWishlistProductIds(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(wishlistService.getWishlistProductIds(user));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<Void> addProductToWishlist(@AuthenticationPrincipal User user, @PathVariable Long productId) {
        wishlistService.addProductToWishlist(user, productId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeProductFromWishlist(@AuthenticationPrincipal User user, @PathVariable Long productId) {
        wishlistService.removeProductFromWishlist(user, productId);
        return ResponseEntity.noContent().build();
    }
}