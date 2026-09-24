package com.eyewear.shop.controller;

import com.eyewear.shop.dto.StoreDTO.*;
import com.eyewear.shop.entity.CartItem;
import com.eyewear.shop.entity.Review;
import com.eyewear.shop.entity.Wishlist;
import com.eyewear.shop.service.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class StoreController {
    private final StoreService storeService;

    // ----- CART API -----
    @GetMapping("/cart/user/{userId}")
    public ResponseEntity<List<CartItem>> getCart(@PathVariable Long userId) {
        return ResponseEntity.ok(storeService.getCart(userId));
    }

    @PostMapping("/cart/user/{userId}")
    public ResponseEntity<CartItem> addToCart(@PathVariable Long userId, @RequestBody CartRequest req) {
        return ResponseEntity.ok(storeService.addToCart(userId, req));
    }

    @PutMapping("/cart/items/{itemId}")
    public ResponseEntity<CartItem> updateCartQuantity(@PathVariable Long itemId, @RequestParam Integer quantity) {
        return ResponseEntity.ok(storeService.updateCartQuantity(itemId, quantity));
    }

    @DeleteMapping("/cart/items/{itemId}")
    public ResponseEntity<String> removeCartItem(@PathVariable Long itemId) {
        storeService.removeCartItem(itemId);
        return ResponseEntity.ok("Xóa sản phẩm khỏi giỏ thành công!");
    }

    @DeleteMapping("/cart/user/{userId}")
    public ResponseEntity<String> clearCart(@PathVariable Long userId) {
        storeService.clearCart(userId);
        return ResponseEntity.ok("Đã làm sạch giỏ hàng!");
    }

    // ----- WISHLIST API -----
    @GetMapping("/wishlist/user/{userId}")
    public ResponseEntity<List<Wishlist>> getWishlist(@PathVariable Long userId) {
        return ResponseEntity.ok(storeService.getWishlist(userId));
    }

    @PostMapping("/wishlist/user/{userId}/product/{productId}")
    public ResponseEntity<Wishlist> addToWishlist(@PathVariable Long userId, @PathVariable Long productId) {
        return ResponseEntity.ok(storeService.addToWishlist(userId, productId));
    }

    @DeleteMapping("/wishlist/user/{userId}/product/{productId}")
    public ResponseEntity<String> removeFromWishlist(@PathVariable Long userId, @PathVariable Long productId) {
        storeService.removeFromWishlist(userId, productId);
        return ResponseEntity.ok("Đã bỏ yêu thích sản phẩm!");
    }

    // ----- REVIEW API -----
    @GetMapping("/products/{productId}/reviews")
    public ResponseEntity<List<Review>> getProductReviews(@PathVariable Long productId) {
        return ResponseEntity.ok(storeService.getProductReviews(productId));
    }

    @PostMapping("/products/{productId}/reviews/user/{userId}")
    public ResponseEntity<Review> addReview(@PathVariable Long userId, @PathVariable Long productId, @RequestBody ReviewRequest req) {
        return ResponseEntity.ok(storeService.addReview(userId, productId, req));
    }
}