package com.eyewear.shop.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductDTO {
    private String name;
    private String productCode;
    private BigDecimal price;
    private String frameMaterial;
    private String color;
    private String targetGender;
    private Integer stockQuantity;
    private String imageUrl;
    private Long categoryId; // Liên kết danh mục
}