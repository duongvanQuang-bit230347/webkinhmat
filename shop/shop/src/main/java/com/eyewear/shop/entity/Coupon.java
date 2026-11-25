package com.eyewear.shop.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "coupons")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "coupon_type", length = 32)
    private CouponType couponType;

    private Integer discountPercent;
    private BigDecimal minOrderValue;
    private BigDecimal maxDiscountAmount;
    private LocalDate expirationDate;

    @Builder.Default
    private Boolean isActive = true;

    public CouponType getCouponType() {
        return couponType == null ? CouponType.PRODUCT_DISCOUNT : couponType;
    }

    public enum CouponType {
        PRODUCT_DISCOUNT,
        FREESHIP
    }
}