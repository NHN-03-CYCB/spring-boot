package com.example.ecommerce.repository;

import com.example.ecommerce.entity.ReviewReply;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewReplyRepository extends JpaRepository<ReviewReply, Long> {
    // Hiện tại chưa cần phương thức tùy chỉnh nào ở đây
}