// src/main/java/com/example/ecommerce/repository/CartRepository.java
package com.example.ecommerce.repository;

import com.example.ecommerce.entity.Cart;
import jakarta.persistence.LockModeType; // Thay đổi chính: Thêm import
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock; // Thay đổi chính: Thêm import

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    /**
     * Sử dụng PESSIMISTIC_WRITE lock để ngăn chặn race condition
     * khi nhiều request cùng lúc cố gắng tạo giỏ hàng cho cùng một user.
     * Database sẽ khóa các bản ghi được chọn cho đến khi transaction kết thúc.
     *
     * @param userId ID của người dùng
     * @return một Optional chứa Cart nếu có
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE) // Thay đổi chính: Thêm lock
    Optional<Cart> findByUserId(Long userId); // Thay đổi chính: Đổi tên phương thức
}