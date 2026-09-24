package com.eyewear.shop.dto;

import lombok.Data;

@Data
public class AddressDTO {
    private String receiverName;
    private String phone;
    private String fullAddress;
    private Boolean isDefault;
}