package com.example.ecommerce.config;

import com.example.ecommerce.entity.Role;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.RoleRepository;
import com.example.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        log.info("Bắt đầu quá trình khởi tạo dữ liệu...");

        if (roleRepository.findByName("ROLE_USER").isEmpty()) {
            Role userRole = new Role();
            userRole.setName("ROLE_USER");
            roleRepository.save(userRole);
            log.info("Đã tạo ROLE_USER");
        }

        if (roleRepository.findByName("ROLE_ADMIN").isEmpty()) {
            Role adminRole = new Role();
            adminRole.setName("ROLE_ADMIN");
            roleRepository.save(adminRole);
            log.info("Đã tạo ROLE_ADMIN");
        }

        if (userRepository.findByEmail("admin@gmail.com").isEmpty()) {
            Optional<Role> adminRoleOpt = roleRepository.findByName("ROLE_ADMIN");
            if (adminRoleOpt.isPresent()) {
                User admin = User.builder()
                        .username("admin")
                        .email("admin@gmail.com")
                        .password(passwordEncoder.encode("123456"))
                        .fullName("Admin")
                        .role(adminRoleOpt.get())
                        .enabled(true) // ✅ THÊM DÒNG NÀY ĐỂ KÍCH HOẠT TÀI KHOẢN ADMIN
                        .build();
                userRepository.save(admin);
                log.info("Đã tạo tài khoản ADMIN mặc định với email: admin@gmail.com");
            } else {
                log.error("Không thể tạo tài khoản admin do không tìm thấy ROLE_ADMIN.");
            }
        }

        log.info("Quá trình khởi tạo dữ liệu hoàn tất.");
    }
}