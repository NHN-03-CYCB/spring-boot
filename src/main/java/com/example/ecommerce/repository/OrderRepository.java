package com.example.ecommerce.repository;

import com.example.ecommerce.dto.OrderStatusStatsDTO;
import com.example.ecommerce.entity.Order;
import com.example.ecommerce.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);
    List<Order> findByUserId(Long userId);

    @Query("SELECT SUM(o.totalPrice) FROM Order o WHERE o.user.id = :userId AND o.status = :status")
    BigDecimal findTotalSpentByUserAndStatus(@Param("userId") Long userId, @Param("status") OrderStatus status);

    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    @Query("SELECT COUNT(o) > 0 FROM Order o JOIN o.orderDetails od WHERE o.user.id = :userId AND od.product.id = :productId AND o.status = 'DELIVERED'")
    boolean existsDeliveredOrderByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);

    @Query("SELECT COALESCE(SUM(o.totalPrice), 0) FROM Order o WHERE o.status = 'DELIVERED' AND o.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal findTotalRevenueBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    Long countOrdersBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT FUNCTION('DATE', o.createdAt), SUM(o.totalPrice) " +
            "FROM Order o WHERE o.status = 'DELIVERED' AND o.createdAt BETWEEN :startDate AND :endDate " +
            "GROUP BY FUNCTION('DATE', o.createdAt) ORDER BY FUNCTION('DATE', o.createdAt)")
    List<Object[]> findRevenueOverTime(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT new com.example.ecommerce.dto.OrderStatusStatsDTO(o.status, COUNT(o)) " +
            "FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate " +
            "GROUP BY o.status")
    List<OrderStatusStatsDTO> findOrderStatusStats(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // ✅ PHƯƠ-NG THỨC NÀY CẦN CÓ ĐỂ TÍNH TỶ LỆ HỦY
    Long countByStatusAndCreatedAtBetween(OrderStatus status, LocalDateTime startDate, LocalDateTime endDate);
}