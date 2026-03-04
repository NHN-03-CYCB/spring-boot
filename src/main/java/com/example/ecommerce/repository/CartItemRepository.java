// src/main/java/com/example/ecommerce/repository/CartItemRepository.java

package com.example.ecommerce.repository;

import com.example.ecommerce.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByCartIdAndProductId(Long cartId, Long productId);

    /**
     * Thêm phương thức này:
     * Nó sẽ tạo một câu lệnh DELETE trực tiếp để xóa tất cả CartItem của một Cart,
     * đảm bảo việc xóa diễn ra ngay lập tức và triệt để trong giao dịch.
     */
    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.cart.id = :cartId")
    void deleteAllByCartId(@Param("cartId") Long cartId);
}