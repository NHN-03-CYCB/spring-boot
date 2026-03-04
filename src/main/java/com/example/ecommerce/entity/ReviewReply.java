package com.example.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "review_replies")
@Getter @Setter
@Builder @NoArgsConstructor @AllArgsConstructor
public class ReviewReply {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "review_id", nullable = false)
    private Review review; // Đánh giá gốc

    @ManyToOne
    @JoinColumn(name = "admin_id", nullable = false)
    private User admin; // Admin phản hồi

    @Column(columnDefinition = "TEXT", nullable = false)
    private String comment;

    @CreationTimestamp
    private LocalDateTime createdAt;
}