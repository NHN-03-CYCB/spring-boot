package com.example.ecommerce.controller;

import com.example.ecommerce.dto.ApplyVoucherResponseDTO;
import com.example.ecommerce.dto.VoucherRequestDTO;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.entity.Voucher;
import com.example.ecommerce.service.VoucherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class VoucherController {

    private final VoucherService voucherService;

    // === ADMIN ENDPOINTS ===
    @PostMapping("/admin/vouchers")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Voucher> createVoucher(@Valid @RequestBody VoucherRequestDTO requestDTO) {
        return new ResponseEntity<>(voucherService.createVoucher(requestDTO), HttpStatus.CREATED);
    }

    @GetMapping("/admin/vouchers")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Voucher>> getAllVouchers() {
        return ResponseEntity.ok(voucherService.getAllVouchers());
    }

    @PutMapping("/admin/vouchers/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Voucher> updateVoucher(@PathVariable Long id, @Valid @RequestBody VoucherRequestDTO requestDTO) {
        return ResponseEntity.ok(voucherService.updateVoucher(id, requestDTO));
    }

    @DeleteMapping("/admin/vouchers/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteVoucher(@PathVariable Long id) {
        voucherService.deleteVoucher(id);
        return ResponseEntity.noContent().build();
    }

    // === USER ENDPOINT ===
    @PostMapping("/vouchers/apply")
    public ResponseEntity<ApplyVoucherResponseDTO> applyVoucher(@RequestBody Map<String, String> payload, @AuthenticationPrincipal User user) {
        String code = payload.get("code");
        BigDecimal currentTotal = new BigDecimal(payload.get("currentTotal"));
        // ✅ SỬA LỖI Ở ĐÂY: Truyền thêm `user` vào phương thức
        return ResponseEntity.ok(voucherService.validateAndCalculateDiscount(code, currentTotal, user));
    }
}