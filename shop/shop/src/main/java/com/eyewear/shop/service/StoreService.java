package com.eyewear.shop.service;

import com.eyewear.shop.dto.StoreDTO.*;
import com.eyewear.shop.entity.*;
import com.eyewear.shop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StoreService {
    private final CartItemRepository cartRepo;
    private final WishlistRepository wishlistRepo;
    private final ReviewRepository reviewRepo;
    private final UserRepository userRepo;
    private final ProductRepository productRepo;

    // ----- GIỎ HÀNG (CART) -----
    public List<CartItem> getCart(Long userId) {
        return cartRepo.findByUserId(userId);
    }

    public CartItem addToCart(Long userId, CartRequest req) {
        // Nếu sản phẩm đã có trong giỏ -> tăng số lượng, chưa có -> tạo mới
        return cartRepo.findByUserIdAndProductId(userId, req.getProductId()).map(item -> {
            item.setQuantity(item.getQuantity() + req.getQuantity());
            return cartRepo.save(item);
        }).orElseGet(() -> {
            User user = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("User không tồn tại"));
            Product product = productRepo.findById(req.getProductId()).orElseThrow(() -> new RuntimeException("Product không tồn tại"));
            CartItem newItem = CartItem.builder().user(user).product(product).quantity(req.getQuantity()).build();
            return cartRepo.save(newItem);
        });
    }

    public CartItem updateCartQuantity(Long cartItemId, Integer quantity) {
        CartItem item = cartRepo.findById(cartItemId).orElseThrow(() -> new RuntimeException("Không tìm thấy item trong giỏ"));
        item.setQuantity(quantity);
        return cartRepo.save(item);
    }

    public void removeCartItem(Long cartItemId) {
        cartRepo.deleteById(cartItemId);
    }

    @Transactional
    public void clearCart(Long userId) {
        cartRepo.deleteAllByUserId(userId);
    }

    // ----- YÊU THÍCH (WISHLIST) -----
    public List<Wishlist> getWishlist(Long userId) {
        return wishlistRepo.findByUserId(userId);
    }

    public Wishlist addToWishlist(Long userId, Long productId) {
        if (wishlistRepo.findByUserIdAndProductId(userId, productId).isPresent()) {
            throw new RuntimeException("Sản phẩm đã có trong danh sách yêu thích");
        }
        User user = userRepo.findById(userId).orElseThrow();
        Product product = productRepo.findById(productId).orElseThrow();
        Wishlist wishlist = Wishlist.builder().user(user).product(product).build();
        return wishlistRepo.save(wishlist);
    }

    public void removeFromWishlist(Long userId, Long productId) {
        Wishlist wishlist = wishlistRepo.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy trong danh sách yêu thích"));
        wishlistRepo.delete(wishlist);
    }

    // ----- ĐÁNH GIÁ (REVIEW) -----
    public List<Review> getProductReviews(Long productId) {
        return reviewRepo.findByProductIdOrderByCreatedAtDesc(productId);
    }

    public Review addReview(Long userId, Long productId, ReviewRequest req) {
        User user = userRepo.findById(userId).orElseThrow();
        Product product = productRepo.findById(productId).orElseThrow();
        Review review = Review.builder()
                .user(user)
                .product(product)
                .rating(req.getRating())
                .comment(req.getComment())
                .build();
        return reviewRepo.save(review);
    }
}