package com.example.ecommerce.controller;

import com.example.ecommerce.service.OrderService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final OrderService orderService;

    @GetMapping("/momo-callback")
    public void momoCallback(@RequestParam("orderId") String momoOrderId,
                             @RequestParam("resultCode") String resultCode,
                             HttpServletResponse httpServletResponse) throws IOException {

        log.info("MoMo Callback received for momoOrderId: {} with resultCode: {}", momoOrderId, resultCode);

        try {
            // Tách lấy ID đơn hàng nội bộ từ chuỗi orderId của MoMo
            // Ví dụ: từ "27-abc-xyz" sẽ lấy ra "27"
            Long internalOrderId = Long.parseLong(momoOrderId.split("-")[0]);

            // Gọi service để xác nhận thanh toán
            orderService.confirmMomoPayment(internalOrderId, resultCode);

            // Chuyển hướng người dùng về trang chi tiết đơn hàng trên frontend
            String frontendRedirectUrl = "http://localhost:5173/orders/" + internalOrderId;
            httpServletResponse.sendRedirect(frontendRedirectUrl);

        } catch (Exception e) {
            log.error("Error processing MoMo callback: {}", e.getMessage());
            // Nếu có lỗi, chuyển hướng về trang giỏ hàng với thông báo lỗi
            httpServletResponse.sendRedirect("http://localhost:5173/cart?payment_status=failed");
        }
    }

    @PostMapping("/momo-ipn")
    public ResponseEntity<Void> momoIpn(@RequestBody Map<String, Object> payload) {
        log.info("MoMo IPN received: {}", payload);
        try {
            String momoOrderId = payload.get("orderId").toString();
            String resultCode = payload.get("resultCode").toString();
            Long internalOrderId = Long.parseLong(momoOrderId.split("-")[0]);

            orderService.confirmMomoPayment(internalOrderId, resultCode);
        } catch (Exception e) {
            log.error("Error processing MoMo IPN: {}", e.getMessage());
        }
        return ResponseEntity.ok().build();
    }
}