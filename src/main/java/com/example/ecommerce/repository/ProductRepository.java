package com.example.ecommerce.repository;

import com.example.ecommerce.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.example.ecommerce.dto.ProductFavoriteStatDTO; // Thêm import
import org.springframework.data.jpa.repository.Query;      // Thêm import

import java.time.LocalDateTime;
import java.util.List;
import com.example.ecommerce.dto.TopProductDTO;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    // Spring Data JPA sẽ tự động tạo query để tìm sản phẩm theo categoryId
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);
    @Query("SELECT p FROM Product p WHERE " +
            "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
            "(:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Product> searchAndFilterProducts(@Param("keyword") String keyword,
                                          @Param("categoryId") Long categoryId,
                                          Pageable pageable);
    // ✅ THÊM PHƯƠNG THỨC NÀY VÀO
    @Query("SELECT new com.example.ecommerce.dto.ProductFavoriteStatDTO(p.id, p.name, p.imageUrl, COUNT(u)) " +
            "FROM Product p LEFT JOIN p.favoritedByUsers u " +
            "GROUP BY p.id, p.name, p.imageUrl " +
            "ORDER BY COUNT(u) DESC")
    List<ProductFavoriteStatDTO> findProductFavoriteStats();
    @Query("SELECT new com.example.ecommerce.dto.TopProductDTO(p.id, p.name, COALESCE(SUM(od.quantity), 0), COALESCE(SUM(od.quantity * od.price), 0)) " +
            "FROM Product p LEFT JOIN p.orderDetails od " +
            "LEFT JOIN od.order o ON o.status = 'DELIVERED' AND o.createdAt BETWEEN :startDate AND :endDate " +
            "GROUP BY p.id, p.name " +
            "ORDER BY COALESCE(SUM(od.quantity), 0) ASC")
    List<TopProductDTO> findLeastSellingProducts(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, Pageable pageable);

}