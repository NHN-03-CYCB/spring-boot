package com.example.ecommerce.service;

import com.example.ecommerce.dto.CreateReviewRequest;
import com.example.ecommerce.dto.ReviewDTO;
import com.example.ecommerce.dto.ReviewReplyDTO;
import com.example.ecommerce.entity.*;
import com.example.ecommerce.enums.OrderStatus;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final ReviewReplyRepository reviewReplyRepository;
    private final FileStorageService fileStorageService;

    /**
     * Lấy tất cả đánh giá cho một sản phẩm (công khai).
     */
    @Transactional(readOnly = true)
    public List<ReviewDTO> getReviewsForProduct(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + productId);
        }
        List<Review> reviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
        return reviews.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    /**
     * Lấy tất cả đánh giá (dành cho trang admin).
     */
    @Transactional(readOnly = true)
    public List<ReviewDTO> getAllReviews() {
        // Sắp xếp để các đánh giá mới nhất lên đầu
        List<Review> reviews = reviewRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        return reviews.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    /**
     * Người dùng tạo một đánh giá mới (sử dụng ảnh Base64).
     */
    @Transactional
    public ReviewDTO createReview(CreateReviewRequest request, User currentUser) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + request.getProductId()));

        // ✅ SỬA LẠI LOGIC KIỂM TRA TẠI ĐÂY
        boolean hasPurchasedAndDelivered = orderRepository.existsDeliveredOrderByUserAndProduct(currentUser.getId(), product.getId());

        if (!hasPurchasedAndDelivered) {
            throw new BadRequestException("Bạn chỉ có thể đánh giá sản phẩm sau khi đã mua và nhận hàng thành công.");
        }

        Review review = new Review();
        review.setProduct(product);
        review.setUser(currentUser);
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        if (request.getImages() != null && !request.getImages().isEmpty()) {
            List<String> imageUrls = request.getImages().stream()
                    .map(fileStorageService::storeBase64Image)
                    .collect(Collectors.toList());
            review.setImageUrls(imageUrls);
        }

        Review savedReview = reviewRepository.save(review);
        updateProductReviewStats(product);
        return convertToDTO(savedReview);
    }

    /**
     * Admin thêm một phản hồi mới.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ReviewDTO addAdminReply(Long reviewId, String replyComment, User admin) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đánh giá với id: " + reviewId));

        if (review.getReply() != null) {
            throw new BadRequestException("Đánh giá này đã được phản hồi.");
        }

        ReviewReply reply = ReviewReply.builder()
                .review(review)
                .admin(admin)
                .comment(replyComment)
                .build();

        // Gán lại quan hệ hai chiều để đảm bảo tính nhất quán
        review.setReply(reply);

        // Chỉ cần lưu review, reply sẽ được lưu theo nhờ CascadeType.ALL
        Review savedReview = reviewRepository.save(review);

        return convertToDTO(savedReview);
    }

    /**
     * Admin cập nhật một phản hồi đã có.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ReviewDTO updateAdminReply(Long reviewId, String updatedComment, User admin) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đánh giá với id: " + reviewId));

        ReviewReply reply = review.getReply();
        if (reply == null) {
            throw new BadRequestException("Đánh giá này chưa có phản hồi để cập nhật.");
        }

        reply.setComment(updatedComment);

        // Lưu lại review thay vì chỉ reply để đảm bảo tất cả được cập nhật
        Review savedReview = reviewRepository.save(review);

        return convertToDTO(savedReview);
    }

    /**
     * Admin xóa một phản hồi.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteAdminReply(Long reviewId, User admin) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đánh giá với id: " + reviewId));

        if (review.getReply() == null) {
            throw new BadRequestException("Đánh giá này không có phản hồi để xóa.");
        }

        // Đặt reply thành null và orphanRemoval=true sẽ tự động xóa record trong bảng review_replies
        review.setReply(null);
        reviewRepository.save(review);
    }

    /**
     * Hàm private: Cập nhật thống kê đánh giá cho sản phẩm.
     */
    private void updateProductReviewStats(Product product) {
        List<Review> reviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(product.getId());
        if (reviews.isEmpty()) {
            product.setAverageRating(0.0);
            product.setReviewCount(0);
        } else {
            double totalRating = reviews.stream().mapToInt(Review::getRating).sum();
            double average = totalRating / reviews.size();
            // Làm tròn đến 1 chữ số thập phân
            product.setAverageRating(Math.round(average * 10.0) / 10.0);
            product.setReviewCount(reviews.size());
        }
        productRepository.save(product);
    }

    /**
     * Hàm private: Chuyển đổi từ Review Entity sang ReviewDTO.
     */
    private ReviewDTO convertToDTO(Review review) {
        ReviewReplyDTO replyDTO = null;
        if (review.getReply() != null) {
            replyDTO = ReviewReplyDTO.builder()
                    .id(review.getReply().getId())
                    .adminName(review.getReply().getAdmin().getFullName())
                    .comment(review.getReply().getComment())
                    .createdAt(review.getReply().getCreatedAt())
                    .build();
        }

        return ReviewDTO.builder()
                .id(review.getId())
                .authorName(review.getUser().getFullName())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .imageUrls(review.getImageUrls())
                .reply(replyDTO)
                .build();
    }
}