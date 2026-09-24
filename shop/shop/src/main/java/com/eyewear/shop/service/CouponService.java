package com.eyewear.shop.service;

import com.eyewear.shop.dto.CouponDTO.*;
import com.eyewear.shop.entity.Coupon;
import com.eyewear.shop.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CouponService {
    private final CouponRepository couponRepo;

    // --- ADMIN ---
    public List<Coupon> getAllCoupons() {
        return couponRepo.findAll();
    }

    public Coupon createCoupon(CouponRequest req) {
        if (couponRepo.existsByCode(req.getCode())) {
            throw new RuntimeException("Mã giảm giá đã tồn tại!");
        }
        Coupon coupon = Coupon.builder()
                .code(req.getCode().toUpperCase()) // Chuẩn hóa viết hoa
                .discountPercent(req.getDiscountPercent())
                .minOrderValue(req.getMinOrderValue())
                .maxDiscountAmount(req.getMaxDiscountAmount())
                .expirationDate(req.getExpirationDate())
                .isActive(req.getIsActive() != null ? req.getIsActive() : true)
                .build();
        return couponRepo.save(coupon);
    }

    public Coupon updateCoupon(Long id, CouponRequest req) {
        Coupon coupon = couponRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mã giảm giá"));

        coupon.setDiscountPercent(req.getDiscountPercent());
        coupon.setMinOrderValue(req.getMinOrderValue());
        coupon.setMaxDiscountAmount(req.getMaxDiscountAmount());
        coupon.setExpirationDate(req.getExpirationDate());
        if (req.getIsActive() != null) coupon.setIsActive(req.getIsActive());

        return couponRepo.save(coupon);
    }

    public void deleteCoupon(Long id) {
        couponRepo.deleteById(id);
    }

    // --- KHÁCH HÀNG: KIỂM TRA MÃ ---
    public CouponValidationResponse validateCoupon(String code, BigDecimal orderValue) {
        CouponValidationResponse res = new CouponValidationResponse();
        Optional<Coupon> optionalCoupon = couponRepo.findByCode(code.toUpperCase());

        if (optionalCoupon.isEmpty()) {
            res.setValid(false);
            res.setMessage("Mã giảm giá không tồn tại!");
            res.setDiscountAmount(BigDecimal.ZERO);
            return res;
        }

        Coupon coupon = optionalCoupon.get();

        if (!coupon.getIsActive()) {
            res.setValid(false);
            res.setMessage("Mã giảm giá đã bị khóa!");
            res.setDiscountAmount(BigDecimal.ZERO);
            return res;
        }

        if (coupon.getExpirationDate().isBefore(LocalDate.now())) {
            res.setValid(false);
            res.setMessage("Mã giảm giá đã hết hạn!");
            res.setDiscountAmount(BigDecimal.ZERO);
            return res;
        }

        if (orderValue.compareTo(coupon.getMinOrderValue()) < 0) {
            res.setValid(false);
            res.setMessage("Đơn hàng chưa đạt giá trị tối thiểu " + coupon.getMinOrderValue() + "đ");
            res.setDiscountAmount(BigDecimal.ZERO);
            return res;
        }

        // Tính toán số tiền được giảm
        BigDecimal discount = orderValue.multiply(BigDecimal.valueOf(coupon.getDiscountPercent())).divide(BigDecimal.valueOf(100));

        // Nếu số tiền giảm lớn hơn mức giảm tối đa cho phép thì lấy mức tối đa
        if (discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
            discount = coupon.getMaxDiscountAmount();
        }

        res.setValid(true);
        res.setMessage("Áp dụng mã thành công!");
        res.setDiscountAmount(discount);
        return res;
    }
}