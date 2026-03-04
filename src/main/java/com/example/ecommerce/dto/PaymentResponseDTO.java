package com.example.ecommerce.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentResponseDTO {
    private String status; // "OK", "REDIRECT"
    private String message;
    private String paymentUrl; // URL thanh toán của MoMo
    private Long orderId;
}