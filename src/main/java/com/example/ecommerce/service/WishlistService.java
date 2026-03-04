package com.example.ecommerce.service;

import com.example.ecommerce.dto.ProductResponseDTO;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;

    @Transactional
    public void addProductToWishlist(User currentUser, Long productId) {
        // ✅ Tải lại đối tượng User "tươi" từ DB
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + productId));

        user.getWishlist().add(product);
        userRepository.save(user);
    }

    @Transactional
    public void removeProductFromWishlist(User currentUser, Long productId) {
        // ✅ Tải lại đối tượng User "tươi" từ DB
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + productId));

        user.getWishlist().remove(product);
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Set<ProductResponseDTO> getWishlist(User currentUser) {
        // ✅ Tải lại đối tượng User "tươi" từ DB
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        return user.getWishlist().stream()
                .map(productService::convertToResponseDTO)
                .collect(Collectors.toSet());
    }

    @Transactional(readOnly = true)
    public Set<Long> getWishlistProductIds(User currentUser) {
        // ✅ Tải lại đối tượng User "tươi" từ DB
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        return user.getWishlist().stream()
                .map(Product::getId)
                .collect(Collectors.toSet());
    }
}