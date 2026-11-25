package com.eyewear.shop.dto;

import com.eyewear.shop.entity.Coupon.CouponType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CouponDTO {
    @Data
    public static class CouponRequest {
        private String code;
        private CouponType couponType;
        private Integer discountPercent;
        private BigDecimal minOrderValue;
        private BigDecimal maxDiscountAmount;
        private LocalDate expirationDate;
        private Boolean isActive;
    }

    @Data
    public static class CouponValidationResponse {
        private boolean isValid;
        private String message;
        private BigDecimal discountAmount;
    }
}