// src/main/java/com/example/ecommerce/service/CartService.java
package com.example.ecommerce.service;

import com.example.ecommerce.dto.CartItemRequestDTO;
import com.example.ecommerce.dto.CartItemResponseDTO;
import com.example.ecommerce.dto.CartResponseDTO;
import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.CartItem;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.repository.CartItemRepository;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    @Transactional
    public CartResponseDTO getCart(User user) {
        Cart cart = getOrCreateCart(user);
        return convertToCartResponseDTO(cart);
    }

    @Transactional
    public CartResponseDTO addItemToCart(User user, CartItemRequestDTO requestDTO) {
        Cart cart = getOrCreateCart(user);
        Product product = productRepository.findById(requestDTO.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + requestDTO.getProductId()));

        if (product.getStockQuantity() < requestDTO.getQuantity()) {
            throw new BadRequestException("Sản phẩm không đủ số lượng tồn kho.");
        }

        Optional<CartItem> existingItemOpt = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId());

        if (existingItemOpt.isPresent()) {
            CartItem existingItem = existingItemOpt.get();
            int newQuantity = existingItem.getQuantity() + requestDTO.getQuantity();
            if (product.getStockQuantity() < newQuantity) {
                throw new BadRequestException("Tổng số lượng sản phẩm trong giỏ vượt quá số lượng tồn kho.");
            }
            existingItem.setQuantity(newQuantity);
            cartItemRepository.save(existingItem);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(requestDTO.getQuantity());
            cart.getCartItems().add(newItem);
            cartRepository.save(cart);
        }

        return convertToCartResponseDTO(cart);
    }

    @Transactional
    public CartResponseDTO updateItemQuantity(User user, Long itemId, int quantity) {
        Cart cart = getOrCreateCart(user);
        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm trong giỏ với id: " + itemId));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Bạn không có quyền thay đổi sản phẩm này.");
        }
        if (cartItem.getProduct().getStockQuantity() < quantity) {
            throw new BadRequestException("Sản phẩm không đủ số lượng tồn kho.");
        }

        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);

        return convertToCartResponseDTO(cart);
    }

    @Transactional
    public CartResponseDTO removeItemFromCart(User user, Long itemId) {
        Cart cart = getOrCreateCart(user);
        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm trong giỏ với id: " + itemId));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Bạn không có quyền xóa sản phẩm này.");
        }

        cart.getCartItems().remove(cartItem);
        cartItemRepository.delete(cartItem);

        return convertToCartResponseDTO(cart);
    }

    // --- Private Helper Methods ---

    private Cart getOrCreateCart(User user) {
        // Thay đổi chính: Cập nhật lời gọi phương thức để khớp với repository
        return cartRepository.findByUserId(user.getId()).orElseGet(() -> {
            Cart newCart = new Cart();
            newCart.setUser(user);
            return cartRepository.save(newCart);
        });
    }

    private CartResponseDTO convertToCartResponseDTO(Cart cart) {
        List<CartItemResponseDTO> itemDTOs = new ArrayList<>();
        if (cart.getCartItems() != null) {
            itemDTOs = cart.getCartItems().stream().map(item -> CartItemResponseDTO.builder()
                    .id(item.getId())
                    .productId(item.getProduct().getId())
                    .productName(item.getProduct().getName())
                    .imageUrl(item.getProduct().getImageUrl()) // Thêm imageUrl
                    .price(item.getProduct().getPrice())
                    .quantity(item.getQuantity())
                    .subtotal(item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                    .build()
            ).collect(Collectors.toList());
        }

        BigDecimal totalPrice = itemDTOs.stream()
                .map(CartItemResponseDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponseDTO.builder()
                .id(cart.getId())
                .cartItems(itemDTOs)
                .totalPrice(totalPrice)
                .build();
    }
}