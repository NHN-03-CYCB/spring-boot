package com.example.ecommerce.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal; // ✅ Thêm import

@Data
@Builder
public class UserResponseDTO {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String role;

    // ✅ THÊM 2 TRƯỜNG NÀY VÀO
    private String tier;
    private BigDecimal totalSpent;

    private String phone;
    private String address;
}