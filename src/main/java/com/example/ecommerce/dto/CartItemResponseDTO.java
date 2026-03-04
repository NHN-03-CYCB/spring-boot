// File: dto/CartItemResponseDTO.java
package com.example.ecommerce.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class CartItemResponseDTO {
    private Long id;
    private Long productId;
    private String productName;
    private String imageUrl; // <--- THÊM DÒNG NÀY VÀO
    private BigDecimal price;
    private int quantity;
    private BigDecimal subtotal;
}