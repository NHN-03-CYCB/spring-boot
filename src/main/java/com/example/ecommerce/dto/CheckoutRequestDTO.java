package com.example.ecommerce.dto;

import com.example.ecommerce.enums.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor; // <-- THÊM DÒNG NÀY
import lombok.Data;
import lombok.NoArgsConstructor;   // <-- THÊM DÒNG NÀY (Để giữ lại constructor rỗng)

@Data
@AllArgsConstructor // <-- THÊM DÒNG NÀY
@NoArgsConstructor  // <-- THÊM DÒNG NÀY
public class CheckoutRequestDTO {
    @NotBlank(message = "Tên người nhận không được để trống")
    private String customerName;

    @NotBlank(message = "Địa chỉ giao hàng không được để trống")
    private String shippingAddress;

    @NotBlank(message = "Số điện thoại không được để trống")
    private String customerPhone;

    @NotNull(message = "Phương thức thanh toán không được để trống")
    private PaymentMethod paymentMethod;

    private String voucherCode; // ✅ Thêm trường này

}