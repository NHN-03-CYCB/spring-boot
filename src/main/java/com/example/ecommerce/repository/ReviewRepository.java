package com.example.ecommerce.repository;

import com.example.ecommerce.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    // ✅ THÊM PHƯƠNG THỨC NÀY VÀO
    List<Review> findByProductIdOrderByCreatedAtDesc(Long productId);

    Iterable<? extends Review> findByUserId(Long id);
}