package com.example.ecommerce.service;

import com.example.ecommerce.dto.*;
import com.example.ecommerce.entity.Role;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.enums.CustomerTier;
import com.example.ecommerce.enums.OrderStatus;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;


@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final OrderRepository orderRepository; // ✅ Thêm dependency này

    private final ReviewRepository reviewRepository;
    private final CartRepository cartRepository;


    // Lấy tất cả người dùng (phân trang)
    public Page<UserResponseDTO> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::convertToResponseDTO);
    }

    // Lấy người dùng theo ID
    public UserResponseDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với id: " + id));
        return convertToResponseDTO(user);
    }

    // Tạo người dùng mới (bởi Admin)
    @Transactional
    public UserResponseDTO createUser(CreateUserRequestDTO requestDTO) {
        if (userRepository.existsByUsername(requestDTO.getUsername())) {
            throw new BadRequestException("Username đã tồn tại");
        }
        if (userRepository.existsByEmail(requestDTO.getEmail())) {
            throw new BadRequestException("Email đã tồn tại");
        }

        // ✅ SỬA LỖI Ở ĐÂY: Thêm tiền tố "ROLE_"
        String roleNameToFind = "ROLE_" + requestDTO.getRoleName().toUpperCase();
        Role role = roleRepository.findByName(roleNameToFind)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò: " + requestDTO.getRoleName()));

        User user = User.builder()
                .username(requestDTO.getUsername())
                .email(requestDTO.getEmail())
                .password(passwordEncoder.encode(requestDTO.getPassword()))
                .fullName(requestDTO.getFullName())
                .role(role)
                .build();

        User savedUser = userRepository.save(user);
        return convertToResponseDTO(savedUser);
    }

    // Cập nhật người dùng (bởi Admin)
    @Transactional
    public UserResponseDTO updateUser(Long id, UpdateUserRequestDTO requestDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với id: " + id));

        // ✅ SỬA LỖI Ở ĐÂY: Thêm tiền tố "ROLE_"
        String roleNameToFind = "ROLE_" + requestDTO.getRoleName().toUpperCase();
        Role role = roleRepository.findByName(roleNameToFind)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò: " + requestDTO.getRoleName()));

        user.setFullName(requestDTO.getFullName());
        user.setRole(role);

        User updatedUser = userRepository.save(user);
        return convertToResponseDTO(updatedUser);
    }

    // Xóa người dùng (bởi Admin)
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + id));

        if (user.getRole().getName().equals("ROLE_ADMIN")) {
            throw new BadRequestException("Không thể xóa tài khoản Admin.");
        }

        // ✅ LOGIC XÓA DỮ LIỆU PHỤ THUỘC TRƯỚC KHI XÓA USER
        // 1. Xóa các đánh giá (reviews) và các dữ liệu liên quan đến nó (review_replies, review_images)
        reviewRepository.deleteAll(reviewRepository.findByUserId(user.getId()));

        // 2. Xóa các đơn hàng (orders) và chi tiết đơn hàng (order_details)
        orderRepository.deleteAll(orderRepository.findByUserId(user.getId()));

        // 3. Xóa giỏ hàng (cart) và các sản phẩm trong giỏ (cart_items)
        cartRepository.findByUserId(user.getId()).ifPresent(cartRepository::delete);

        // 4. (Wishlist sẽ được xóa tự động nhờ cấu hình @JoinTable)

        // 5. Cuối cùng, xóa người dùng
        userRepository.delete(user);
    }

    @Transactional
    public User updateMyProfile(User currentUser, UpdateMyProfileRequestDTO requestDTO) {
        // Tải lại user từ DB để đảm bảo đang làm việc với đối tượng được quản lý
        User userToUpdate = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng."));

        userToUpdate.setFullName(requestDTO.getFullName());
        userToUpdate.setPhone(requestDTO.getPhone());
        userToUpdate.setAddress(requestDTO.getAddress());

        return userRepository.save(userToUpdate);
    }
    // Hàm chuyển đổi sang DTO
    public UserResponseDTO convertToResponseDTO(User user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole() != null ? user.getRole().getName() : null)
                .tier(user.getTier() != null ? user.getTier().name() : null)
                .totalSpent(user.getTotalSpent())
                .phone(user.getPhone())
                .address(user.getAddress())
                .build();
    }

    @Transactional
    public void updateUserTier(User user) {
        // 1. Tính tổng số tiền đã chi tiêu cho các đơn hàng đã hoàn thành
        BigDecimal totalSpent = orderRepository.findTotalSpentByUserAndStatus(user.getId(), OrderStatus.DELIVERED);
        user.setTotalSpent(totalSpent == null ? BigDecimal.ZERO : totalSpent);

        // 2. Xác định hạng mới dựa trên tổng chi tiêu
        CustomerTier newTier = CustomerTier.BRONZE; // Mặc định
        if (totalSpent != null) {
            if (totalSpent.compareTo(new BigDecimal("20000000")) >= 0) { // Trên 20 triệu
                newTier = CustomerTier.GOLD;
            } else if (totalSpent.compareTo(new BigDecimal("5000000")) >= 0) { // Từ 5 triệu đến dưới 20 triệu
                newTier = CustomerTier.SILVER;
            }
        }

        user.setTier(newTier);
        userRepository.save(user);
    }

    @Transactional
    public void changePassword(User currentUser, ChangePasswordRequestDTO requestDTO) {
        // 1. Xác thực mật khẩu hiện tại
        if (!passwordEncoder.matches(requestDTO.getCurrentPassword(), currentUser.getPassword())) {
            throw new BadCredentialsException("Mật khẩu hiện tại không chính xác.");
        }

        // 2. Mã hóa và cập nhật mật khẩu mới
        currentUser.setPassword(passwordEncoder.encode(requestDTO.getNewPassword()));

        // 3. Lưu lại thông tin người dùng
        userRepository.save(currentUser);
    }
}