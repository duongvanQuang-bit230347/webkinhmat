package com.eyewear.shop.entity;

import jakarta.persistence.*;
import lombok.*;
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
    private String code; // Ví dụ: GIAM10, FREESHIP

    private Integer discountPercent; // % giảm giá (VD: 10%)

    private BigDecimal minOrderValue; // Đơn tối thiểu để áp dụng (VD: 500.000đ)

    private BigDecimal maxDiscountAmount; // Giảm tối đa (VD: 100.000đ)

    private LocalDate expirationDate; // Ngày hết hạn

    @Builder.Default
    private Boolean isActive = true;
}