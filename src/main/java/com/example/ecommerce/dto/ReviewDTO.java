package com.example.ecommerce.dto;
import java.util.List; // Thêm import

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ReviewDTO {
    private Long id;
    private String authorName; // Tên người đánh giá
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
    private ReviewReplyDTO reply; // Phản hồi của admin
    private List<String> imageUrls;
}