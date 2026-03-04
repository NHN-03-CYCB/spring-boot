package com.example.ecommerce.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class OrderDetailResponseDTO {
    private Long productId;
    private String productName;
    private int quantity;
    private BigDecimal price; // Giá tại thời điểm mua
    private String imageUrl;
}