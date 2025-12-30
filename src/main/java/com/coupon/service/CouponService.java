package com.coupon.service;

import com.coupon.domain.Coupon;
import com.coupon.dto.CouponRequestDTO;
import com.coupon.dto.CouponResponseDTO;
import com.coupon.exception.CouponAlreadyExistsException;
import com.coupon.exception.CouponNotFoundException;
import com.coupon.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;

    @Transactional
    public CouponResponseDTO createCoupon(CouponRequestDTO request) {
        String sanitizedCode = sanitizeCode(request.getCode());

        if (couponRepository.existsByCodeAndDeletedFalse(sanitizedCode)) {
            throw new CouponAlreadyExistsException("Coupon with code " + sanitizedCode + " already exists");
        }

        Coupon coupon = Coupon.builder()
                .code(sanitizedCode)
                .description(request.getDescription())
                .discountValue(request.getDiscountValue())
                .expirationDate(request.getExpirationDate())
                .published(request.getPublished() != null ? request.getPublished() : false)
                .build();

        coupon.validateBusinessRules();

        Coupon savedCoupon = couponRepository.save(coupon);
        return CouponResponseDTO.fromEntity(savedCoupon);
    }

    @Transactional(readOnly = true)
    public CouponResponseDTO getCouponById(Long id) {
        Coupon coupon = couponRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new CouponNotFoundException("Coupon not found with id: " + id));
        return CouponResponseDTO.fromEntity(coupon);
    }

    @Transactional(readOnly = true)
    public CouponResponseDTO getCouponByCode(String code) {
        String sanitizedCode = sanitizeCode(code);
        Coupon coupon = couponRepository.findByCodeAndDeletedFalse(sanitizedCode)
                .orElseThrow(() -> new CouponNotFoundException("Coupon not found with code: " + sanitizedCode));
        return CouponResponseDTO.fromEntity(coupon);
    }

    @Transactional(readOnly = true)
    public List<CouponResponseDTO> getAllCoupons() {
        return couponRepository.findAllByDeletedFalse().stream()
                .map(CouponResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteCoupon(Long id) {
        Coupon coupon = couponRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new CouponNotFoundException("Coupon not found with id: " + id));

        coupon.softDelete();
        couponRepository.save(coupon);
    }

    private String sanitizeCode(String rawCode) {
        if (rawCode == null) {
            throw new IllegalArgumentException("Code cannot be null");
        }
        String sanitized = rawCode.replaceAll("[^a-zA-Z0-9]", "");
        if (sanitized.length() != 6) {
            throw new IllegalArgumentException("Code must have exactly 6 alphanumeric characters after removing special characters");
        }
        return sanitized.toUpperCase();
    }
}

