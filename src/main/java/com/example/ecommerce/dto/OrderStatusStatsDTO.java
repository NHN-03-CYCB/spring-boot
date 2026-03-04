package com.example.ecommerce.dto;

import com.example.ecommerce.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrderStatusStatsDTO {
    private OrderStatus status;
    private Long count;
}