package com.eyewear.shop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "product_images")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductImage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnore // Ẩn đi khi trả về JSON để tránh lặp vô tận
    private Product product;

    @Column(nullable = false)
    private String imageUrl;

    @Builder.Default
    private Boolean isMain = false; // Ảnh đại diện
}