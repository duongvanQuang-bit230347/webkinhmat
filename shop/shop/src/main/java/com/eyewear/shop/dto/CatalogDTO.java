package com.eyewear.shop.dto;

import lombok.Data;

public class CatalogDTO {

    @Data
    public static class ImageRequest {
        private String imageUrl;
        private Boolean isMain;
    }

    @Data
    public static class VariantRequest {
        private String color;
        private String size;
        private Integer stockQuantity;
    }
}