package com.example.ecommerce.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ReviewReplyDTO {
    private Long id;
    private String adminName;
    private String comment;
    private LocalDateTime createdAt;
}