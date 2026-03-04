package com.example.ecommerce.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.List;

@Entity
@Table(name = "products")
@Data
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(name = "stock")
    private int stockQuantity;

    private String brand;

    @Column(name = "power")
    private String powerBtu;

    @Column(name = "image_url")
    private String imageUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;
    @OneToMany(mappedBy = "product")
    private List<OrderDetail> orderDetails;
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "average_rating", columnDefinition = "DECIMAL(3,2) default 0.0")
    private double averageRating = 0.0;

    @Column(name = "review_count", columnDefinition = "INT default 0")
    private int reviewCount = 0;

    // ✅ SỬA LẠI DÒNG NÀY: THÊM KHỞI TẠO "= new HashSet<>()"
    @ManyToMany(mappedBy = "wishlist")
    private Set<User> favoritedByUsers = new HashSet<>();
}