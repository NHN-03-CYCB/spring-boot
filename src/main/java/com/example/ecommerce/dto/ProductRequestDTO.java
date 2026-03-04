// src/main/java/com/example/ecommerce/dto/ProductRequestDTO.java
package com.example.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductRequestDTO {
    @NotBlank(message = "Tên sản phẩm không được để trống")
    private String name;
    private String description;
    @NotNull(message = "Giá không được để trống")
    @Positive(message = "Giá phải là số dương")
    private BigDecimal price;
    @NotNull(message = "Số lượng tồn kho không được để trống")
    @Positive(message = "Số lượng phải là số dương")
    private int stockQuantity;
    private String brand;
    private String powerBtu;
    @NotNull(message = "ID danh mục không được để trống")
    private Long categoryId;

    // THAY ĐỔI: Thêm trường này để nhận dữ liệu ảnh Base64
    private String imageData;
}