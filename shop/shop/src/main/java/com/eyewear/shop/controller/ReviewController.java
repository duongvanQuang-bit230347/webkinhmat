package com.eyewear.shop.controller;

import com.eyewear.shop.entity.Product;
import com.eyewear.shop.entity.Review;
import com.eyewear.shop.entity.User;
import com.eyewear.shop.repository.ProductRepository;
import com.eyewear.shop.repository.ReviewRepository;
import com.eyewear.shop.repository.UserRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewRepository reviewRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;

    @Data
    public static class ReviewRequest {
        private Integer rating;
        private String comment;
    }

    // Đã đổi tên hàm thành findByProductIdOrderByCreatedAtDesc cho đồng bộ 100%
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<Map<String, Object>>> getProductReviews(@PathVariable Long productId) {
        List<Map<String, Object>> result = reviewRepo.findByProductIdOrderByCreatedAtDesc(productId).stream().map(r -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("rating", r.getRating());
            map.put("comment", r.getComment());
            map.put("reviewerName", r.getUser() != null ? r.getUser().getFullName() : "Khách hàng");
            return map;
        }).toList();

        return ResponseEntity.ok(result);
    }

    @PostMapping("/product/{productId}/user/{userId}")
    public ResponseEntity<?> addReview(
            @PathVariable Long productId,
            @PathVariable Long userId,
            @RequestBody ReviewRequest req) {

        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        Review review = new Review();
        review.setProduct(product);
        review.setUser(user);
        review.setRating(req.getRating());
        review.setComment(req.getComment());

        reviewRepo.save(review);
        return ResponseEntity.ok("Cảm ơn bạn đã đánh giá!");
    }
}