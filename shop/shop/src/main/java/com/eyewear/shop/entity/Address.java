package com.eyewear.shop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "addresses")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore // Tránh lỗi lặp vô tận khi trả về JSON
    private User user;

    private String receiverName; // Tên người nhận
    private String phone;        // SĐT người nhận
    private String fullAddress;  // Địa chỉ cụ thể

    @Builder.Default
    private Boolean isDefault = false; // Địa chỉ mặc định
}