package com.example.ecommerce.controller;

import com.example.ecommerce.dto.CreateReviewRequest;
import com.example.ecommerce.dto.ReviewDTO;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    // Endpoint công khai: Lấy tất cả đánh giá của một sản phẩm
    @GetMapping("/products/{productId}/reviews")
    public ResponseEntity<List<ReviewDTO>> getReviewsForProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(reviewService.getReviewsForProduct(productId));
    }

    @PostMapping("/reviews")
    public ResponseEntity<ReviewDTO> createReview(@Valid @RequestBody CreateReviewRequest request,
                                                  @AuthenticationPrincipal User currentUser) {
        return new ResponseEntity<>(reviewService.createReview(request, currentUser), HttpStatus.CREATED);
    }

    // Endpoint cho Admin: Phản hồi một đánh giá
    @PostMapping("/admin/reviews/{reviewId}/reply")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ReviewDTO> addAdminReply(@PathVariable Long reviewId,
                                                   @RequestBody Map<String, String> payload,
                                                   @AuthenticationPrincipal User admin) {
        String replyComment = payload.get("comment");
        return ResponseEntity.ok(reviewService.addAdminReply(reviewId, replyComment, admin));
    }

    // ✅ THÊM ENDPOINT MỚI NÀY VÀO
    @GetMapping("/admin/reviews")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ReviewDTO>> getAllReviews() {
        return ResponseEntity.ok(reviewService.getAllReviews());
    }

    @PutMapping("/admin/reviews/{reviewId}/reply")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ReviewDTO> updateAdminReply(@PathVariable Long reviewId,
                                                      @RequestBody Map<String, String> payload,
                                                      @AuthenticationPrincipal User admin) {
        String updatedComment = payload.get("comment");
        return ResponseEntity.ok(reviewService.updateAdminReply(reviewId, updatedComment, admin));
    }

    @DeleteMapping("/admin/reviews/{reviewId}/reply")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAdminReply(@PathVariable Long reviewId,
                                                 @AuthenticationPrincipal User admin) {
        reviewService.deleteAdminReply(reviewId, admin);
        return ResponseEntity.noContent().build();
    }
}