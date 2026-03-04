package com.example.ecommerce.controller;

import com.example.ecommerce.dto.*;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // Endpoint để user đặt hàng
    @PostMapping
    public ResponseEntity<PaymentResponseDTO> placeOrder(@AuthenticationPrincipal User user,
                                                         @Valid @RequestBody CheckoutRequestDTO requestDTO) throws Exception {
        PaymentResponseDTO response = orderService.placeOrder(user, requestDTO);
        return ResponseEntity.ok(response);
    }

    // Endpoint để user xem lịch sử đơn hàng
    @GetMapping
    public ResponseEntity<Page<OrderResponseDTO>> getOrderHistory(@AuthenticationPrincipal User user, Pageable pageable) {
        return ResponseEntity.ok(orderService.getOrdersForUser(user, pageable));
    }

    // Endpoint để user xem chi tiết một đơn hàng
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> getOrderDetails(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderDetailsForUser(user, id));
    }

    // --- ENDPOINT MỚI ---
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelOrder(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        String reason = request.get("reason");
        if (reason == null || reason.trim().isEmpty()) {
            throw new BadRequestException("Lý do hủy không được để trống.");
        }
        orderService.cancelOrder(user, id, reason);
        return ResponseEntity.ok().build();
    }

    // Thêm phương thức này vào trong class OrderController
    @PostMapping("/buy-now")
    public ResponseEntity<PaymentResponseDTO> buyNow(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody BuyNowRequestDTO requestDTO) throws Exception {

        PaymentResponseDTO response = orderService.placeOrderForSingleProduct(user, requestDTO);
        return ResponseEntity.ok(response);
    }

    // Thêm phương thức này vào
    @PostMapping("/selective-checkout")
    public ResponseEntity<PaymentResponseDTO> selectiveCheckout(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody SelectiveCheckoutRequestDTO requestDTO) throws Exception {

        PaymentResponseDTO response = orderService.placeOrderForSelectedItems(user, requestDTO);
        return ResponseEntity.ok(response);
    }


}