package com.eyewear.shop.repository;

import com.eyewear.shop.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    // Sửa lại đúng chuẩn tên hàm mà StoreService của bạn đang gọi
    List<Review> findByProductIdOrderByCreatedAtDesc(Long productId);
}