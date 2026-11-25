package com.eyewear.shop.controller;

import com.eyewear.shop.dto.CouponDTO.*;
import com.eyewear.shop.entity.Coupon;
import com.eyewear.shop.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CouponController {
    private final CouponService couponService;

    @GetMapping("/coupons/validate")
    public ResponseEntity<CouponValidationResponse> validateCoupon(
            @RequestParam String code,
            @RequestParam BigDecimal orderValue) {
        return ResponseEntity.ok(couponService.validateCoupon(code, orderValue));
    }

    @GetMapping("/vouchers/cart/{userId}")
    public ResponseEntity<CouponService.CartQuote> getCartVouchers(
            @PathVariable("userId") Long userId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(couponService.cartQuote(userId));
    }

    @GetMapping("/admin/coupons")
    public ResponseEntity<List<Coupon>> getAllCoupons() {
        return ResponseEntity.ok(couponService.getAllCoupons());
    }

    @PostMapping("/admin/coupons")
    public ResponseEntity<Coupon> createCoupon(@RequestBody CouponRequest req) {
        return ResponseEntity.ok(couponService.createCoupon(req));
    }

    @PutMapping("/admin/coupons/{id}")
    public ResponseEntity<Coupon> updateCoupon(@PathVariable Long id,
                                               @RequestBody CouponRequest req) {
        return ResponseEntity.ok(couponService.updateCoupon(id, req));
    }

    @DeleteMapping("/admin/coupons/{id}")
    public ResponseEntity<String> deleteCoupon(@PathVariable Long id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.ok("Xóa mã giảm giá thành công!");
    }
}