package com.eyewear.shop.dto;

import lombok.Data;

public class StoreDTO {

    @Data
    public static class CartRequest {
        private Long productId;
        private Integer quantity;
    }

    @Data
    public static class ReviewRequest {
        private Integer rating;
        private String comment;
    }
}