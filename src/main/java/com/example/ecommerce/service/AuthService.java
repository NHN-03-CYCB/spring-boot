package com.example.ecommerce.service;

import com.example.ecommerce.dto.AuthResponse;
import com.example.ecommerce.dto.RegisterRequest;
import com.example.ecommerce.dto.UserResponseDTO;
import com.example.ecommerce.entity.Role;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.repository.RoleRepository;
import com.example.ecommerce.repository.UserRepository;
import com.example.ecommerce.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    private final EmailService emailService; // ✅ Thêm dependency này

    @Transactional
    public User register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new BadRequestException("Email đã được sử dụng");
        }
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new BadRequestException("Username đã được sử dụng");
        }

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Role 'ROLE_USER'."));

        User user = User.builder()
                .username(req.getUsername())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .fullName(req.getFullName())
                .role(userRole)
                .enabled(false) // Mặc định tài khoản chưa kích hoạt
                .build();

        // Tạo và lưu token xác thực
        String token = UUID.randomUUID().toString();
        user.setVerificationToken(token);
        user.setTokenExpiryDate(LocalDateTime.now().plusHours(24)); // Token có hiệu lực 24 giờ

        User savedUser = userRepository.save(user);

        // Gửi email xác thực
        emailService.sendVerificationEmail(savedUser.getEmail(), token);

        return savedUser;
    }

    @Transactional
    public String verifyEmail(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new BadRequestException("Token xác thực không hợp lệ hoặc đã hết hạn."));

        if (user.getTokenExpiryDate().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Token xác thực đã hết hạn.");
        }

        user.setEnabled(true);
        user.setVerificationToken(null); // Xóa token sau khi đã xác thực
        user.setTokenExpiryDate(null);
        userRepository.save(user);

        return "Xác thực tài khoản thành công!";
    }

    // ... trong file AuthService.java

    @Transactional
    public AuthResponse login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Sai email hoặc mật khẩu"));

        // ✅ THÊM ĐOẠN KIỂM TRA NÀY
        if (!user.isEnabled()) {
            throw new BadCredentialsException("Tài khoản của bạn chưa được kích hoạt. Vui lòng kiểm tra email.");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadCredentialsException("Sai email hoặc mật khẩu");
        }

        String accessToken = jwtUtil.generateToken(user.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());

        user.setRefreshToken(refreshToken);
        user.setRefreshTokenExpiryDate(LocalDateTime.now().plusSeconds(jwtUtil.getRefreshExpiration() / 1000));
        userRepository.save(user);

        UserResponseDTO userDTO = userService.convertToResponseDTO(user);

        return AuthResponse.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .userInfo(userDTO)
                .build();
    }

    @Transactional
    public AuthResponse refreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isEmpty()) {
            throw new BadRequestException("Refresh token không được để trống.");
        }

        User user = userRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new BadCredentialsException("Refresh token không hợp lệ hoặc không tồn tại."));

        if (user.getRefreshTokenExpiryDate().isBefore(LocalDateTime.now())) {
            user.setRefreshToken(null);
            user.setRefreshTokenExpiryDate(null);
            userRepository.save(user);
            throw new BadCredentialsException("Refresh token đã hết hạn. Vui lòng đăng nhập lại.");
        }

        String newAccessToken = jwtUtil.generateToken(user.getEmail());

        return AuthResponse.builder()
                .token(newAccessToken)
                .refreshToken(refreshToken) // Gửi lại refresh token cũ
                .userInfo(userService.convertToResponseDTO(user))
                .build();
    }

    @Transactional
    public void logout(User user) {
        // Tải lại user từ DB để đảm bảo đang làm việc với đối tượng được quản lý
        User managedUser = userRepository.findById(user.getId()).orElse(null);
        if (managedUser != null) {
            managedUser.setRefreshToken(null);
            managedUser.setRefreshTokenExpiryDate(null);
            userRepository.save(managedUser);
        }
    }
}