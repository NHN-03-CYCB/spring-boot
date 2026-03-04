package com.example.ecommerce.dto;

import com.example.ecommerce.enums.OrderStatus;
import com.example.ecommerce.enums.PaymentMethod;
import com.example.ecommerce.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class  OrderResponseDTO {
    private Long id;
    private UserResponseDTO user; // Thông tin người đặt hàng
    private List<OrderDetailResponseDTO> orderDetails;
    private LocalDateTime createdAt;
    private BigDecimal totalPrice;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    // Thêm các trường về địa chỉ, SĐT... nếu bạn đã lưu chúng trong Entity Order
    // ✅ THÊM CÁC TRƯỜNG NÀY VÀO
    private String customerName;
    private String shippingAddress;
    private String customerPhone;
    private String cancellationReason;
}