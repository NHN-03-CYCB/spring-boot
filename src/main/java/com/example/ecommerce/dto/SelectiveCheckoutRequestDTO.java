package com.example.ecommerce.dto;

import com.example.ecommerce.enums.PaymentMethod;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class SelectiveCheckoutRequestDTO {
    // Thông tin giao hàng
    @NotBlank(message = "Tên người nhận không được để trống")
    private String customerName;

    @NotBlank(message = "Địa chỉ giao hàng không được để trống")
    private String shippingAddress;

    @NotBlank(message = "Số điện thoại không được để trống")
    private String customerPhone;

    @NotNull(message = "Phương thức thanh toán không được để trống")
    private PaymentMethod paymentMethod;

    // Danh sách ID của các mục trong giỏ hàng được chọn để thanh toán
    @NotEmpty(message = "Phải chọn ít nhất một sản phẩm để thanh toán.")
    private List<Long> cartItemIds;

    private String voucherCode; // ✅ Thêm trường này

}