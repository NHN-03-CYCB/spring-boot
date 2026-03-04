package com.example.ecommerce.dto;

import lombok.Data;

@Data
public class UpdateMyProfileRequestDTO {
    // Cho phép cập nhật cả 3 trường này
    private String fullName;
    private String phone;
    private String address;
}