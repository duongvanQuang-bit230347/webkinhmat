package com.eyewear.shop.dto;

import lombok.Data;

public class UserDTO {
    @Data
    public static class ProfileRequest {
        private String fullName;
        private String phone;
        private String address; // Địa chỉ chính
    }

    @Data
    public static class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;
    }
}