package com.eyewear.shop.dto;

import lombok.Data;
import java.util.List;

public class OrderDTO {
    @Data
    public static class CheckoutRequest {
        private Long userId;
        private String customerName;
        private String phone;
        private String shippingAddress;
        private String note;
        private List<OrderItem> items;
        private String couponCode;
        private String shippingCouponCode;
    }

    @Data
    public static class OrderItem {
        private Long productId;
        private Integer quantity;

        private Boolean hasPrescription;
        private Double leftEyeSph;
        private Double leftEyeCyl;
        private Integer leftEyeAxis;
        private Double rightEyeSph;
        private Double rightEyeCyl;
        private Integer rightEyeAxis;
        private Double pd;
    }

    @Data
    public static class CartCheckoutRequest {
        private String customerName;
        private String phone;
        private String shippingAddress;
        private String note;
        private Long prescriptionId;
        private String couponCode;
        private String shippingCouponCode;
    }
}