package com.example.ecommerce.entity;

import com.example.ecommerce.enums.CustomerTier;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class User implements UserDetails {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true)
    private String username;

    @Column(nullable=false, unique=true)
    private String email;

    @Column(nullable=false)
    private String password;

    private String fullName;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id")
    private Role role;

    // --- CÁC TRƯỜNG MỚI ĐỂ XÁC THỰC EMAIL ---
    private boolean enabled = false; // "Công tắc" bật/tắt tài khoản

    private String verificationToken; // Mã token gửi qua email

    private LocalDateTime tokenExpiryDate; // Thời gian hết hạn của token

    private String phone;

    @Column(columnDefinition = "TEXT") // Dùng TEXT để lưu được địa chỉ dài
    private String address;

    // --- Các trường đã thêm trước đó ---
    @Enumerated(EnumType.STRING)
    private CustomerTier tier = CustomerTier.BRONZE;
    private BigDecimal totalSpent = BigDecimal.ZERO;
    private String refreshToken;
    private LocalDateTime refreshTokenExpiryDate;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_wishlist",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    private Set<Product> wishlist = new HashSet<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;


    // --- CẬP NHẬT PHƯƠNG THỨC CỦA UserDetails ---
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (role == null) {
            return List.of();
        }
        return List.of(new SimpleGrantedAuthority(role.getName()));
    }

    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return email; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() {
        return this.enabled; // Trả về giá trị của trường 'enabled'
    }
}