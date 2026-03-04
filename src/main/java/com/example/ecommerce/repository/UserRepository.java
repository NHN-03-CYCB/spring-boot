package com.example.ecommerce.repository;

import com.example.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    Optional<User> findByRefreshToken(String refreshToken);
    Optional<User> findByVerificationToken(String token);
    Long countByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);


}
