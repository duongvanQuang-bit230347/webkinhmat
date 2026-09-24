package com.eyewear.shop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @Transient // Không lưu vào DB, chỉ dùng để trả về tên người đánh giá ra JSON
    private String reviewerName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnore
    private Product product;

    private Integer rating; // 1 đến 5 sao
    private String comment;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @PostLoad // Tự động lấy tên User gán vào reviewerName sau khi load từ DB
    public void onLoad() {
        if (user != null) {
            this.reviewerName = user.getFullName();
        }
    }
}