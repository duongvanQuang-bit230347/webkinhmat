package com.eyewear.shop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String productCode;

    @Column(nullable = false)
    private BigDecimal price;

    private String frameMaterial;
    private String color;
    private String targetGender; // Nam, Nữ, Unisex
    private Integer stockQuantity;

    // Ép kiểu cột này thành LONGTEXT để lưu mọi loại link ảnh dài
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
}