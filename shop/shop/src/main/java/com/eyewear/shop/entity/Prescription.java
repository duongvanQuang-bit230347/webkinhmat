package com.eyewear.shop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "prescriptions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Prescription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    private String recordName; // Tên gợi nhớ. VD: "Độ cận tháng 9", "Độ của em trai"

    // Mắt trái (OS)
    private Double leftEyeSph;
    private Double leftEyeCyl;
    private Integer leftEyeAxis;

    // Mắt phải (OD)
    private Double rightEyeSph;
    private Double rightEyeCyl;
    private Integer rightEyeAxis;

    private Double pd; // Khoảng cách đồng tử (Pupillary Distance)

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}