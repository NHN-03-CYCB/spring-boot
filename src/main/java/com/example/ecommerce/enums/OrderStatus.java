package com.example.ecommerce.enums;

public enum OrderStatus {
    PENDING,
    AWAITING_PAYMENT, // Chờ thanh toán
    CONFIRMED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELED
}