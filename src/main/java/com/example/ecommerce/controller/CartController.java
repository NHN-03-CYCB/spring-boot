package com.example.ecommerce.controller;

import com.example.ecommerce.dto.CartItemRequestDTO;
import com.example.ecommerce.dto.CartResponseDTO;
import com.example.ecommerce.dto.UpdateCartItemRequestDTO;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // Lấy giỏ hàng
    @GetMapping
    public ResponseEntity<CartResponseDTO> getCart(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(cartService.getCart(user));
    }

    // Thêm sản phẩm
    @PostMapping("/items")
    public ResponseEntity<CartResponseDTO> addItemToCart(@AuthenticationPrincipal User user,
                                                         @Valid @RequestBody CartItemRequestDTO requestDTO) {
        return ResponseEntity.ok(cartService.addItemToCart(user, requestDTO));
    }

    // Cập nhật số lượng
    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartResponseDTO> updateItemQuantity(@AuthenticationPrincipal User user,
                                                              @PathVariable Long itemId,
                                                              @Valid @RequestBody UpdateCartItemRequestDTO requestDTO) {
        return ResponseEntity.ok(cartService.updateItemQuantity(user, itemId, requestDTO.getQuantity()));
    }

    // Xóa sản phẩm
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CartResponseDTO> removeItemFromCart(@AuthenticationPrincipal User user,
                                                              @PathVariable Long itemId) {
        return ResponseEntity.ok(cartService.removeItemFromCart(user, itemId));
    }
}