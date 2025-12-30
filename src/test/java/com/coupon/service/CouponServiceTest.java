package com.coupon.service;

import com.coupon.domain.Coupon;
import com.coupon.domain.CouponStatus;
import com.coupon.dto.CouponRequestDTO;
import com.coupon.dto.CouponResponseDTO;
import com.coupon.exception.CouponAlreadyExistsException;
import com.coupon.exception.CouponNotFoundException;
import com.coupon.repository.CouponRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private CouponService couponService;

    @Test
    void createCoupon_success() {
        CouponRequestDTO request = CouponRequestDTO.builder()
                .code("abc123")
                .description("Test coupon")
                .discountValue(new BigDecimal("10.00"))
                .expirationDate(LocalDate.now().plusDays(10))
                .published(true)
                .build();

        Coupon saved = createCouponEntity(1L, "ABC123", new BigDecimal("10.00"));

        when(couponRepository.existsByCodeAndDeletedFalse(eq("ABC123"))).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenReturn(saved);

        CouponResponseDTO response = couponService.createCoupon(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("ABC123", response.getCode());
        assertEquals(new BigDecimal("10.00"), response.getDiscountValue());
        verify(couponRepository).save(any(Coupon.class));
    }

    @Test
    void createCoupon_alreadyExists() {
        CouponRequestDTO request = CouponRequestDTO.builder()
                .code("abc123")
                .description("Test coupon")
                .discountValue(new BigDecimal("10.00"))
                .expirationDate(LocalDate.now().plusDays(10))
                .published(true)
                .build();

        when(couponRepository.existsByCodeAndDeletedFalse(eq("ABC123"))).thenReturn(true);

        assertThrows(CouponAlreadyExistsException.class, () -> couponService.createCoupon(request));
        verify(couponRepository, never()).save(any());
    }

    @Test
    void createCoupon_invalidCode() {
        CouponRequestDTO request = CouponRequestDTO.builder()
                .code("ab!c")
                .description("Test coupon")
                .discountValue(new BigDecimal("10.00"))
                .expirationDate(LocalDate.now().plusDays(10))
                .published(true)
                .build();

        assertThrows(IllegalArgumentException.class, () -> couponService.createCoupon(request));
        verify(couponRepository, never()).save(any());
    }

    @Test
    void getCouponById_notFound() {
        when(couponRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.empty());

        assertThrows(CouponNotFoundException.class, () -> couponService.getCouponById(1L));
    }

    @Test
    void getAllCoupons_returnsList() {
        Coupon c1 = createCouponEntity(1L, "ABC123", new BigDecimal("5.00"));
        Coupon c2 = createCouponEntity(2L, "DEF456", new BigDecimal("5.00"));

        when(couponRepository.findAllByDeletedFalse()).thenReturn(List.of(c1, c2));

        List<CouponResponseDTO> result = couponService.getAllCoupons();

        assertEquals(2, result.size());
        assertEquals("ABC123", result.get(0).getCode());
        assertEquals("DEF456", result.get(1).getCode());
    }

    private Coupon createCouponEntity(Long id, String code, BigDecimal discountValue) {
        return Coupon.builder()
                .id(id)
                .code(code)
                .description("desc")
                .discountValue(discountValue)
                .expirationDate(LocalDate.now().plusDays(5))
                .published(false)
                .redeemed(false)
                .status(CouponStatus.ACTIVE)
                .deleted(false)
                .createdAt(LocalDateTime.now())
                .build();
    }
}

