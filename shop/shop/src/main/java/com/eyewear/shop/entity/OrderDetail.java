package com.eyewear.shop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_details")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderDetail {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    @JsonIgnore
    private Order order;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private Integer quantity;
    private BigDecimal unitPrice;

    // --- Thông số độ kính (Dành riêng cho đồ án kính mắt) ---
    private Boolean hasPrescription; // Khách có cắt kính theo độ không?

    // Mắt trái (OS)
    private Double leftEyeSph;  // Độ cận/viễn (-2.00)
    private Double leftEyeCyl;  // Độ loạn (-0.50)
    private Integer leftEyeAxis; // Trục (90)

    // Mắt phải (OD)
    private Double rightEyeSph;
    private Double rightEyeCyl;
    private Integer rightEyeAxis;

    private Double pd; // Khoảng cách đồng tử
}