package com.coupon.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupons")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 6)
    private String code;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal discountValue;

    @Column(nullable = false)
    private LocalDate expirationDate;

    @Column(nullable = false)
    private Boolean published;

    @Column(nullable = false)
    private Boolean redeemed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CouponStatus status;

    @Column(nullable = false)
    private Boolean deleted;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.published == null) {
            this.published = false;
        }
        if (this.redeemed == null) {
            this.redeemed = false;
        }
        if (this.status == null) {
            this.status = CouponStatus.ACTIVE;
        }
        if (this.deleted == null) {
            this.deleted = false;
        }
    }

    public void validateBusinessRules() {
        validateCode();
        validateDiscountValue();
        validateExpirationDate();
    }

    private void validateCode() {
        if (code == null || code.length() != 6) {
            throw new IllegalArgumentException("Code must have exactly 6 characters");
        }
    }

    private void validateDiscountValue() {
        if (discountValue == null || discountValue.compareTo(new BigDecimal("0.5")) < 0) {
            throw new IllegalArgumentException("Discount value must be at least 0.5");
        }
    }

    private void validateExpirationDate() {
        if (expirationDate == null || expirationDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Expiration date cannot be in the past");
        }
    }

    public void softDelete() {
        if (this.deleted) {
            throw new IllegalStateException("Coupon is already deleted");
        }
        this.deleted = true;
        this.status = CouponStatus.DELETED;
        this.deletedAt = LocalDateTime.now();
    }

    public String sanitizeCode(String rawCode) {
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

