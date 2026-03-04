package com.example.ecommerce.service;

import com.example.ecommerce.dto.ApplyVoucherResponseDTO;
import com.example.ecommerce.dto.VoucherRequestDTO;
import com.example.ecommerce.entity.Voucher;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.repository.VoucherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.ecommerce.entity.User; // ✅ THÊM IMPORT


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VoucherService {

    private final VoucherRepository voucherRepository;

    @Transactional(readOnly = true)
    public List<Voucher> getAllVouchers() {
        return voucherRepository.findAll();
    }

    @Transactional
    public Voucher createVoucher(VoucherRequestDTO dto) {
        voucherRepository.findByCode(dto.getCode()).ifPresent(v -> {
            throw new BadRequestException("Mã voucher '" + dto.getCode() + "' đã tồn tại.");
        });

        Voucher voucher = new Voucher();
        mapDtoToEntity(dto, voucher);
        return voucherRepository.save(voucher);
    }

    @Transactional
    public Voucher updateVoucher(Long id, VoucherRequestDTO dto) {
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy voucher với id: " + id));

        voucherRepository.findByCode(dto.getCode()).ifPresent(existingVoucher -> {
            if (!existingVoucher.getId().equals(id)) {
                throw new BadRequestException("Mã voucher '" + dto.getCode() + "' đã tồn tại.");
            }
        });

        mapDtoToEntity(dto, voucher);
        return voucherRepository.save(voucher);
    }

    @Transactional
    public void deleteVoucher(Long id) {
        if (!voucherRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy voucher với id: " + id);
        }
        voucherRepository.deleteById(id);
    }

    private void mapDtoToEntity(VoucherRequestDTO dto, Voucher entity) {
        entity.setCode(dto.getCode());
        entity.setDiscountType(dto.getDiscountType());
        entity.setDiscountValue(dto.getDiscountValue());
        entity.setExpiryDate(dto.getExpiryDate());
        entity.setMinPurchaseAmount(dto.getMinPurchaseAmount());
        entity.setUsageLimit(dto.getUsageLimit());
        entity.setActive(dto.isActive());
        entity.setTargetTier(dto.getTargetTier()); // ✅ Thêm dòng này

    }

    @Transactional(readOnly = true)
    public ApplyVoucherResponseDTO validateAndCalculateDiscount(String code, BigDecimal currentTotal, User user) {
        if (code == null || code.trim().isEmpty()) {
            return new ApplyVoucherResponseDTO(false, "Vui lòng nhập mã voucher.", BigDecimal.ZERO, currentTotal, null);
        }

        Voucher voucher = voucherRepository.findByCode(code).orElse(null);

        // --- Bắt đầu chuỗi kiểm tra ---
        if (voucher == null) {
            return new ApplyVoucherResponseDTO(false, "Mã voucher không hợp lệ.", BigDecimal.ZERO, currentTotal, null);
        }
        if (!voucher.isActive()) {
            return new ApplyVoucherResponseDTO(false, "Voucher này không còn hoạt động.", BigDecimal.ZERO, currentTotal, null);
        }
        if (voucher.getExpiryDate().isBefore(LocalDate.now())) {
            return new ApplyVoucherResponseDTO(false, "Voucher đã hết hạn.", BigDecimal.ZERO, currentTotal, null);
        }
        if (voucher.getTimesUsed() >= voucher.getUsageLimit()) {
            return new ApplyVoucherResponseDTO(false, "Voucher đã hết lượt sử dụng.", BigDecimal.ZERO, currentTotal, null);
        }
        if (voucher.getMinPurchaseAmount() != null && currentTotal.compareTo(voucher.getMinPurchaseAmount()) < 0) {
            String message = String.format("Đơn hàng phải đạt giá trị tối thiểu %s để áp dụng.", formatCurrency(voucher.getMinPurchaseAmount()));
            return new ApplyVoucherResponseDTO(false, message, BigDecimal.ZERO, currentTotal, null);
        }
        // ✅ LOGIC KIỂM TRA HẠNG THÀNH VIÊN
        if (voucher.getTargetTier() != null && voucher.getTargetTier() != user.getTier()) {
            String message = String.format("Voucher này chỉ dành cho thành viên hạng %s.", voucher.getTargetTier().toString());
            return new ApplyVoucherResponseDTO(false, message, BigDecimal.ZERO, currentTotal, null);
        }
        // --- Kết thúc chuỗi kiểm tra ---

        // Tính toán giảm giá
        BigDecimal discountAmount;
        if (voucher.getDiscountType() == com.example.ecommerce.enums.DiscountType.PERCENTAGE) {
            discountAmount = currentTotal.multiply(voucher.getDiscountValue()).divide(new BigDecimal(100));
        } else {
            discountAmount = voucher.getDiscountValue();
        }

        BigDecimal finalAmount = currentTotal.subtract(discountAmount);
        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {
            finalAmount = BigDecimal.ZERO;
        }

        return new ApplyVoucherResponseDTO(true, "Áp dụng voucher thành công!", discountAmount, finalAmount, code);
    }

    // Helper để format tiền tệ trong message lỗi
    private String formatCurrency(BigDecimal amount) {
        return new java.text.DecimalFormat("#,###₫").format(amount);
    }
}