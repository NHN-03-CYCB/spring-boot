package com.example.ecommerce.entity;

import com.example.ecommerce.enums.DiscountType;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.ecommerce.enums.CustomerTier; // Thêm import


@Entity
@Table(name = "vouchers")
@Data
public class Voucher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code; // Mã voucher, ví dụ: SALE15

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DiscountType discountType; // Loại giảm giá

    @Column(nullable = false)
    private BigDecimal discountValue; // Giá trị giảm (ví dụ: 15 cho 15%, hoặc 50000 cho 50,000đ)

    @Column(nullable = false)
    private LocalDate expiryDate; // Ngày hết hạn

    @Column(name = "min_purchase_amount")
    private BigDecimal minPurchaseAmount; // Số tiền mua tối thiểu để áp dụng

    @Column(name = "usage_limit")
    private int usageLimit; // Tổng số lượt có thể sử dụng

    @Column(name = "times_used")
    private int timesUsed = 0; // Số lượt đã sử dụng

    // ✅ SỬA LẠI TRƯỜNG NÀY
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Enumerated(EnumType.STRING)
    private CustomerTier targetTier;
}