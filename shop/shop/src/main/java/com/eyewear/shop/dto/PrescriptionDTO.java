package com.eyewear.shop.dto;

import lombok.Data;

@Data
public class PrescriptionDTO {
    private String recordName;
    private Double leftEyeSph;
    private Double leftEyeCyl;
    private Integer leftEyeAxis;
    private Double rightEyeSph;
    private Double rightEyeCyl;
    private Integer rightEyeAxis;
    private Double pd;
}