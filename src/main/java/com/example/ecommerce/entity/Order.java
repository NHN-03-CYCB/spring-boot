package com.example.ecommerce.entity;

import com.example.ecommerce.enums.OrderStatus;
import com.example.ecommerce.enums.PaymentMethod;
import com.example.ecommerce.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "total_price", nullable = false)
    private BigDecimal totalPrice;

    // ✅ TRƯỜNG STATUS ĐÚNG DUY NHẤT
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private OrderStatus status;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderDetail> orderDetails;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 20)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", length = 20)
    private PaymentStatus paymentStatus;

    @Column(name = "cancellation_reason")
    private String cancellationReason;

    // ✅ THÊM 3 DÒNG NÀY VÀO BÊN TRONG CLASS ORDER
    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "shipping_address", nullable = false)
    private String shippingAddress;

    @Column(name = "customer_phone", nullable = false)
    private String customerPhone;
    // Trường 'order_status' không còn cần thiết nếu đã có 'status'
    // Nếu bạn vẫn muốn giữ nó, hãy đảm bảo nó cũng được chú thích đúng
    // @Column(name = "order_status")
    // private String orderStatus;

    // ✅ THÊM 2 TRƯỜNG NÀY VÀO
    @Column(name = "applied_voucher_code")
    private String appliedVoucherCode;

    @Column(name = "discount_amount")
    private BigDecimal discountAmount;
}