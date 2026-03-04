package com.example.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsSummaryDTO {
    private BigDecimal totalRevenue;
    private Long totalOrders;
    private Long newUsers;
    private Double cancellationRate; // ✅ Thêm trường này

}