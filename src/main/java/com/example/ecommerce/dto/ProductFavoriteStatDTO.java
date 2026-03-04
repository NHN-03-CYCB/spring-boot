package com.example.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductFavoriteStatDTO {
    private Long productId;
    private String productName;
    private String imageUrl;
    private Long favoriteCount; // Tổng số lượt yêu thích
}