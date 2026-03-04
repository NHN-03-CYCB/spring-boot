package com.example.ecommerce.dto;

import com.example.ecommerce.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// ✅ THÊM CÁC ANNOTATION NÀY
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOrderStatusRequestDTO {

    @NotNull(message = "Trạng thái không được để trống")
    private OrderStatus status;
}