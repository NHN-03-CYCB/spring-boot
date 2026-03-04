package com.example.ecommerce.repository;

import com.example.ecommerce.dto.TopProductDTO;
import com.example.ecommerce.entity.OrderDetail;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.example.ecommerce.entity.Product; // ✅ Thêm import


import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {

    void deleteAllByOrderId(Long orderId);

    @Query("SELECT new com.example.ecommerce.dto.TopProductDTO(od.product.id, od.product.name, SUM(od.quantity), SUM(od.quantity * od.price)) " +
            "FROM OrderDetail od JOIN od.order o " +
            "WHERE o.status = 'DELIVERED' AND o.createdAt BETWEEN :startDate AND :endDate " +
            "GROUP BY od.product.id, od.product.name " +
            "ORDER BY SUM(od.quantity * od.price) DESC")
    List<TopProductDTO> findTopSellingProducts(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, Pageable pageable);

    @Query("SELECT od.product FROM OrderDetail od JOIN od.order o WHERE o.status = 'DELIVERED' GROUP BY od.product ORDER BY SUM(od.quantity) DESC")
    List<Product> findBestSellingProducts(Pageable pageable);
    @Query("SELECT new com.example.ecommerce.dto.TopProductDTO(p.id, p.name, COALESCE(SUM(od.quantity), 0), COALESCE(SUM(od.quantity * od.price), 0)) " +
            "FROM Product p LEFT JOIN p.orderDetails od " +
            "WHERE od.order IS NULL OR (od.order.status = 'DELIVERED' AND od.order.createdAt BETWEEN :startDate AND :endDate) " +
            "GROUP BY p.id, p.name " +
            "ORDER BY COALESCE(SUM(od.quantity), 0) ASC")
    List<TopProductDTO> findWorstSellingProducts(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, Pageable pageable);
}
