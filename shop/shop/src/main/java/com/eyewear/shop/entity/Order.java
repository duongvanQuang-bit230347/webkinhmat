package com.eyewear.shop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId; // Có thể null nếu khách không đăng nhập (mua vãng lai)
    private String customerName;
    private String phone;
    private String shippingAddress;
    private String note;
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;

    @Builder.Default
    private String paymentMethod = "COD"; // Mặc định chỉ có COD

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderDetail> orderDetails;

    public enum OrderStatus {
        PENDING, CONFIRMED, PREPARING, SHIPPING, COMPLETED, CANCELLED
    }
}