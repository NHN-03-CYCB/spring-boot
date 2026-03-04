package com.example.ecommerce.dto;

import com.example.ecommerce.enums.CustomerTier;
import com.example.ecommerce.enums.DiscountType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class VoucherRequestDTO {

    @NotBlank(message = "Mã voucher không được để trống")
    private String code;

    @NotNull(message = "Loại giảm giá không được để trống")
    private DiscountType discountType;

    @NotNull(message = "Giá trị giảm giá không được để trống")
    @Positive(message = "Giá trị giảm giá phải là số dương")
    private BigDecimal discountValue;

    @NotNull(message = "Ngày hết hạn không được để trống")
    @Future(message = "Ngày hết hạn phải là một ngày trong tương lai")
    private LocalDate expiryDate;

    private BigDecimal minPurchaseAmount;

    @NotNull(message = "Giới hạn lượt sử dụng không được để trống")
    @Positive(message = "Giới hạn lượt sử dụng phải là số dương")
    private int usageLimit;

    // ✅ SỬA LẠI TRƯỜNG NÀY
    @NotNull(message = "Trạng thái hoạt động không được để trống")
    private boolean active;

    private CustomerTier targetTier;
}