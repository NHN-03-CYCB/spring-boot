package com.example.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplyVoucherResponseDTO {
    private boolean success;
    private String message;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private String appliedVoucherCode;
}