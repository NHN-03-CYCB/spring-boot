package com.example.ecommerce.service;

import com.example.ecommerce.dto.*;
import com.example.ecommerce.entity.*;
import com.example.ecommerce.enums.OrderStatus;
import com.example.ecommerce.enums.PaymentMethod;
import com.example.ecommerce.enums.PaymentStatus;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ForbiddenAccessException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final MomoService momoService;
    private final VoucherService voucherService;
    private final VoucherRepository voucherRepository;
    private final UserService userService;

    @Transactional
    public PaymentResponseDTO placeOrder(User user, CheckoutRequestDTO requestDTO) throws Exception {
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("Không tìm thấy giỏ hàng của bạn."));
        if (cart.getCartItems() == null || cart.getCartItems().isEmpty()) {
            throw new BadRequestException("Giỏ hàng của bạn đang trống.");
        }
        return createOrderAndProcessPayment(user, requestDTO, new ArrayList<>(cart.getCartItems()));
    }

    @Transactional
    public PaymentResponseDTO placeOrderForSingleProduct(User user, BuyNowRequestDTO requestDTO) throws Exception {
        Product product = productRepository.findById(requestDTO.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + requestDTO.getProductId()));
        if (product.getStockQuantity() < requestDTO.getQuantity()) {
            throw new BadRequestException("Sản phẩm " + product.getName() + " không đủ hàng.");
        }
        CartItem tempCartItem = new CartItem();
        tempCartItem.setProduct(product);
        tempCartItem.setQuantity(requestDTO.getQuantity());

        CheckoutRequestDTO checkoutRequest = new CheckoutRequestDTO(
                requestDTO.getCustomerName(), requestDTO.getShippingAddress(), requestDTO.getCustomerPhone(),
                requestDTO.getPaymentMethod(), requestDTO.getVoucherCode()
        );
        return createOrderAndProcessPayment(user, checkoutRequest, List.of(tempCartItem));
    }

    @Transactional
    public PaymentResponseDTO placeOrderForSelectedItems(User user, SelectiveCheckoutRequestDTO requestDTO) throws Exception {
        List<Long> cartItemIds = requestDTO.getCartItemIds();
        List<CartItem> selectedItems = cartItemRepository.findAllById(cartItemIds);
        if (selectedItems.isEmpty() || selectedItems.stream().anyMatch(item -> !item.getCart().getUser().getId().equals(user.getId()))) {
            throw new BadRequestException("Các sản phẩm được chọn không hợp lệ.");
        }

        CheckoutRequestDTO checkoutRequest = new CheckoutRequestDTO(
                requestDTO.getCustomerName(), requestDTO.getShippingAddress(), requestDTO.getCustomerPhone(),
                requestDTO.getPaymentMethod(), requestDTO.getVoucherCode()
        );
        return createOrderAndProcessPayment(user, checkoutRequest, selectedItems);
    }

    private PaymentResponseDTO createOrderAndProcessPayment(User user, CheckoutRequestDTO requestDTO, List<CartItem> items) throws Exception {
        Order order = createInitialOrder(user, requestDTO);
        Order savedOrder = orderRepository.save(order);

        List<OrderDetail> orderDetails = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (CartItem item : items) {
            Product product = item.getProduct();
            if (product.getStockQuantity() < item.getQuantity()) {
                throw new BadRequestException("Sản phẩm '" + product.getName() + "' không đủ hàng.");
            }
            OrderDetail detail = new OrderDetail();
            detail.setOrder(savedOrder);
            detail.setProduct(product);
            detail.setQuantity(item.getQuantity());
            detail.setPrice(product.getPrice());
            orderDetails.add(detail);
            totalPrice = totalPrice.add(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        savedOrder.setOrderDetails(orderDetails);

        BigDecimal finalPrice = totalPrice;
        String voucherCode = requestDTO.getVoucherCode();

        if (voucherCode != null && !voucherCode.trim().isEmpty()) {
            // ✅ SỬA LỖI Ở ĐÂY: Truyền thêm `user` vào phương thức
            ApplyVoucherResponseDTO voucherResponse = voucherService.validateAndCalculateDiscount(voucherCode, totalPrice, user);

            if (!voucherResponse.isSuccess()) {
                throw new BadRequestException(voucherResponse.getMessage());
            }
            finalPrice = voucherResponse.getFinalAmount();
            savedOrder.setDiscountAmount(voucherResponse.getDiscountAmount());
            savedOrder.setAppliedVoucherCode(voucherResponse.getAppliedVoucherCode());

            Voucher voucher = voucherRepository.findByCode(voucherCode).orElseThrow(() -> new BadRequestException("Mã voucher không hợp lệ."));
            voucher.setTimesUsed(voucher.getTimesUsed() + 1);
            voucherRepository.save(voucher);
        }

        savedOrder.setTotalPrice(finalPrice);
        orderRepository.save(savedOrder);

        if (requestDTO.getPaymentMethod() == PaymentMethod.COD) {
            updateStockAndRemoveCartItems(items);
            return createSuccessResponse(savedOrder, "Đặt hàng thành công!");
        } else {
            return createMomoRedirectResponse(savedOrder);
        }
    }

    private void updateStockAndRemoveCartItems(List<CartItem> cartItems) {
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            if (product != null) {
                int newStock = product.getStockQuantity() - item.getQuantity();
                if (newStock < 0) {
                    throw new BadRequestException("Sản phẩm '" + product.getName() + "' đã hết hàng trong quá trình xử lý.");
                }
                product.setStockQuantity(newStock);
                productRepository.save(product);
            }
        }
        List<CartItem> itemsToDelete = cartItems.stream().filter(ci -> ci.getId() != null).collect(Collectors.toList());
        if (!itemsToDelete.isEmpty()) {
            cartItemRepository.deleteAll(itemsToDelete);
        }
    }

    // =================================================================================
    // CÁC HÀM GET, UPDATE, DELETE VÀ HELPER KHÁC (KHÔNG THAY ĐỔI)
    // =================================================================================

    @Transactional
    public void confirmMomoPayment(Long orderId, String resultCode) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + orderId));

        if (order.getStatus() == OrderStatus.AWAITING_PAYMENT) {
            if ("0".equals(resultCode)) {
                order.setPaymentStatus(PaymentStatus.PAID);
                order.setStatus(OrderStatus.CONFIRMED);
                processSuccessfulOrder(order);
            } else {
                order.setPaymentStatus(PaymentStatus.FAILED);
                order.setStatus(OrderStatus.CANCELED);
                restoreStockForOrder(order);
            }
            orderRepository.save(order);
        }
    }

    @Transactional
    public void deleteOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với id: " + id));
        orderRepository.delete(order);
    }

    @Transactional
    public void cancelOrder(User user, Long orderId, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + orderId));

        if (!order.getUser().getId().equals(user.getId())) {
            throw new ForbiddenAccessException("Bạn không có quyền hủy đơn hàng này.");
        }

        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED && order.getStatus() != OrderStatus.AWAITING_PAYMENT) {
            throw new BadRequestException("Không thể hủy đơn hàng ở trạng thái này.");
        }

        order.setStatus(OrderStatus.CANCELED);
        order.setCancellationReason(reason);
        orderRepository.save(order);

        if (order.getPaymentStatus() != PaymentStatus.PAID) {
            restoreStockForOrder(order);
        }
    }

    @Transactional(readOnly = true)
    public Page<OrderResponseDTO> getOrdersForUser(User user, Pageable pageable) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable)
                .map(this::convertToResponseDTO);
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderDetailsForUser(User user, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + orderId));
        if (!order.getUser().getId().equals(user.getId())) {
            throw new ForbiddenAccessException("Bạn không có quyền truy cập đơn hàng này.");
        }
        return convertToResponseDTO(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponseDTO> getAllOrders(Pageable pageable) {
        return orderRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::convertToResponseDTO);
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderByIdForAdmin(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + orderId));
        return convertToResponseDTO(order);
    }

    @Transactional
    public OrderResponseDTO updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + orderId));

        order.setStatus(newStatus);

        if (newStatus == OrderStatus.DELIVERED) {
            order.setPaymentStatus(PaymentStatus.PAID);
            // ✅ GỌI HÀM CẬP NHẬT HẠNG KHI ĐƠN HÀNG HOÀN THÀNH
            if(order.getUser() != null) {
                userService.updateUserTier(order.getUser());
            }
        }

        Order updatedOrder = orderRepository.save(order);
        return convertToResponseDTO(updatedOrder);
    }

    private Order createInitialOrder(User user, CheckoutRequestDTO requestDTO) {
        Order order = new Order();
        order.setUser(user);
        order.setCustomerName(requestDTO.getCustomerName());
        order.setShippingAddress(requestDTO.getShippingAddress());
        order.setCustomerPhone(requestDTO.getCustomerPhone());
        order.setPaymentMethod(requestDTO.getPaymentMethod());

        if (requestDTO.getPaymentMethod() == PaymentMethod.COD) {
            order.setStatus(OrderStatus.CONFIRMED);
            order.setPaymentStatus(PaymentStatus.PENDING);
        } else {
            order.setStatus(OrderStatus.AWAITING_PAYMENT);
            order.setPaymentStatus(PaymentStatus.PENDING);
        }

        order.setTotalPrice(BigDecimal.ZERO);
        return order;
    }



    private void processSuccessfulOrder(Order order) {
        List<Long> productIdsInOrder = order.getOrderDetails().stream()
                .map(detail -> detail.getProduct().getId())
                .collect(Collectors.toList());

        cartRepository.findByUserId(order.getUser().getId()).ifPresent(cart -> {
            List<CartItem> itemsToRemove = cart.getCartItems().stream()
                    .filter(cartItem -> productIdsInOrder.contains(cartItem.getProduct().getId()))
                    .collect(Collectors.toList());
            updateStockAndRemoveCartItems(itemsToRemove);
        });
    }

    private void restoreStockForOrder(Order order) {
        for (OrderDetail detail : order.getOrderDetails()) {
            Product product = detail.getProduct();
            if (product != null) {
                product.setStockQuantity(product.getStockQuantity() + detail.getQuantity());
                productRepository.save(product);
            }
        }
    }

    private PaymentResponseDTO createSuccessResponse(Order order, String message) {
        return PaymentResponseDTO.builder()
                .status("OK")
                .message(message)
                .orderId(order.getId())
                .build();
    }

    private PaymentResponseDTO createMomoRedirectResponse(Order order) throws Exception {
        String paymentUrl = momoService.createPaymentUrl(order.getId(), order.getTotalPrice().longValue(), "Thanh toan don hang #" + order.getId());
        return PaymentResponseDTO.builder()
                .status("REDIRECT")
                .message("Vui lòng thanh toán qua MoMo.")
                .paymentUrl(paymentUrl)
                .orderId(order.getId())
                .build();
    }

    private OrderResponseDTO convertToResponseDTO(Order order) {
        List<OrderDetailResponseDTO> detailDTOs = new ArrayList<>();
        if (order.getOrderDetails() != null) {
            detailDTOs = order.getOrderDetails().stream()
                    .map(detail -> {
                        Product product = detail.getProduct();
                        return OrderDetailResponseDTO.builder()
                                .productId(product != null ? product.getId() : null)
                                .productName(product != null ? product.getName() : "Sản phẩm đã bị xóa")
                                .quantity(detail.getQuantity())
                                .price(detail.getPrice())
                                .imageUrl(product != null ? product.getImageUrl() : null)
                                .build();
                    })
                    .collect(Collectors.toList());
        }

        UserResponseDTO userDTO;
        if (order.getUser() != null) {
            userDTO = UserResponseDTO.builder()
                    .id(order.getUser().getId())
                    .username(order.getUser().getUsername())
                    .email(order.getUser().getEmail())
                    .fullName(order.getUser().getFullName())
                    .role(order.getUser().getRole().getName())
                    .build();
        } else {
            userDTO = UserResponseDTO.builder()
                    .id(-1L)
                    .fullName("Người dùng khách (hoặc đã bị xóa)")
                    .build();
        }

        return OrderResponseDTO.builder()
                .id(order.getId())
                .user(userDTO)
                .orderDetails(detailDTOs)
                .createdAt(order.getCreatedAt())
                .totalPrice(order.getTotalPrice())
                .status(order.getStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .customerName(order.getCustomerName())
                .shippingAddress(order.getShippingAddress())
                .customerPhone(order.getCustomerPhone())
                .cancellationReason(order.getCancellationReason())
                .build();
    }
}