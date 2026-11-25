package com.eyewear.shop.service;

import com.eyewear.shop.dto.CouponDTO.CouponRequest;
import com.eyewear.shop.dto.CouponDTO.CouponValidationResponse;
import com.eyewear.shop.entity.CartItem;
import com.eyewear.shop.entity.Coupon;
import com.eyewear.shop.entity.Coupon.CouponType;
import com.eyewear.shop.repository.CartItemRepository;
import com.eyewear.shop.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CouponService {
    private static final BigDecimal SHIPPING_FEE = BigDecimal.valueOf(30_000);
    private static final ZoneId COUPON_TIME_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final String COUPON_NOT_FOUND = "Mã giảm giá không tồn tại!";

    private final CouponRepository couponRepo;
    private final CartItemRepository cartRepo;

    public record VoucherOption(
            String code,
            String label,
            BigDecimal discountAmount) {}

    public record CartQuote(
            BigDecimal subtotal,
            BigDecimal shippingFee,
            List<VoucherOption> productVouchers,
            List<VoucherOption> shippingVouchers) {}

    public record Pricing(
            BigDecimal productDiscount,
            BigDecimal shippingFee,
            BigDecimal shippingDiscount,
            String couponCode,
            String shippingCouponCode) {}

    public List<Coupon> getAllCoupons() {
        return couponRepo.findAll();
    }

    public Coupon createCoupon(CouponRequest req) {
        String code = normalizeCode(req.getCode());

        if (code == null || code.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Vui lòng nhập mã giảm giá hợp lệ!");
        }

        if (couponRepo.existsByCode(code)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Mã giảm giá đã tồn tại!");
        }

        Coupon coupon = Coupon.builder().code(code).build();
        CouponType type = req.getCouponType() == null
                ? CouponType.PRODUCT_DISCOUNT
                : req.getCouponType();

        updateCouponDetails(coupon, req, type);
        return couponRepo.save(coupon);
    }

    public Coupon updateCoupon(Long id, CouponRequest req) {
        Coupon coupon = couponRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy mã giảm giá"));

        CouponType type = req.getCouponType() == null
                ? coupon.getCouponType()
                : req.getCouponType();

        updateCouponDetails(coupon, req, type);
        return couponRepo.save(coupon);
    }

    public void deleteCoupon(Long id) {
        couponRepo.deleteById(id);
    }

    public CouponValidationResponse validateCoupon(String code, BigDecimal orderValue) {
        String normalized = normalizeCode(code);
        if (normalized == null) {
            return invalidCoupon(COUPON_NOT_FOUND);
        }

        return couponRepo.findByCode(normalized)
                .map(coupon -> validateProductCoupon(coupon, orderValue))
                .orElseGet(() -> invalidCoupon(COUPON_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public CartQuote cartQuote(Long userId) {
        List<CartItem> items = cartRepo.findByUserId(userId);
        if (items.isEmpty()) {
            return new CartQuote(BigDecimal.ZERO, BigDecimal.ZERO, List.of(), List.of());
        }

        BigDecimal subtotal = items.stream()
                .map(item -> item.getProduct().getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<VoucherOption> productVouchers = new ArrayList<>();
        List<VoucherOption> shippingVouchers = new ArrayList<>();

        for (Coupon coupon : couponRepo.findAll()) {
            String code = normalizeCode(coupon.getCode());
            if (code == null) {
                continue;
            }

            if (coupon.getCouponType() == CouponType.FREESHIP) {
                CouponValidationResponse result = validateShippingCoupon(coupon, subtotal);
                if (result.isValid()) {
                    shippingVouchers.add(new VoucherOption(
                            code, code + " · Miễn phí vận chuyển", result.getDiscountAmount()));
                }
            } else {
                CouponValidationResponse result = validateProductCoupon(coupon, subtotal);
                if (result.isValid() && result.getDiscountAmount().signum() > 0) {
                    productVouchers.add(new VoucherOption(
                            code,
                            code + " · Giảm " + coupon.getDiscountPercent() + "%",
                            result.getDiscountAmount()));
                }
            }
        }

        return new CartQuote(subtotal, SHIPPING_FEE, productVouchers, shippingVouchers);
    }

    public Pricing price(String couponCode, String shippingCouponCode, BigDecimal subtotal) {
        String productCode = normalizeCode(couponCode);
        String shippingCode = normalizeCode(shippingCouponCode);

        BigDecimal productDiscount = productCode == null
                ? BigDecimal.ZERO
                : requireValid(validateCoupon(productCode, subtotal));

        BigDecimal shippingDiscount = BigDecimal.ZERO;
        if (shippingCode != null) {
            Coupon coupon = couponRepo.findByCode(shippingCode)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, COUPON_NOT_FOUND));
            shippingDiscount = requireValid(validateShippingCoupon(coupon, subtotal));
        }

        return new Pricing(
                productDiscount, SHIPPING_FEE, shippingDiscount, productCode, shippingCode);
    }

    private static CouponValidationResponse validateProductCoupon(Coupon coupon, BigDecimal subtotal) {
        if (coupon.getCouponType() == CouponType.FREESHIP) {
            return invalidCoupon("Mã này chỉ dùng để giảm phí vận chuyển.");
        }

        String rejection = checkEligibility(coupon, subtotal);
        if (rejection != null) {
            return invalidCoupon(rejection);
        }

        if (coupon.getDiscountPercent() == null || coupon.getMaxDiscountAmount() == null) {
            return invalidCoupon("Mã giảm giá chưa được cấu hình đầy đủ!");
        }

        BigDecimal discount = subtotal
                .multiply(BigDecimal.valueOf(coupon.getDiscountPercent()))
                .movePointLeft(2)
                .min(coupon.getMaxDiscountAmount())
                .max(BigDecimal.ZERO)
                .min(subtotal.max(BigDecimal.ZERO));

        return validCoupon(discount);
    }

    private static CouponValidationResponse validateShippingCoupon(Coupon coupon, BigDecimal subtotal) {
        if (coupon.getCouponType() != CouponType.FREESHIP) {
            return invalidCoupon("Mã này chỉ dùng để giảm tiền sản phẩm.");
        }

        String rejection = checkEligibility(coupon, subtotal);
        return rejection == null ? validCoupon(SHIPPING_FEE) : invalidCoupon(rejection);
    }

    private static void updateCouponDetails(Coupon coupon, CouponRequest req, CouponType type) {
        if (req.getMinOrderValue() == null || req.getMinOrderValue().signum() < 0
                || req.getExpirationDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Vui lòng nhập giá trị đơn tối thiểu từ 0 đ và ngày hết hạn.");
        }

        Integer discountPercent = req.getDiscountPercent();
        BigDecimal maxDiscount = req.getMaxDiscountAmount();

        if (type == CouponType.PRODUCT_DISCOUNT
                && (discountPercent == null || discountPercent < 1 || discountPercent > 100
                || maxDiscount == null || maxDiscount.signum() <= 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Mức giảm phải từ 1% đến 100% và tiền giảm tối đa phải lớn hơn 0 đ.");
        }

        coupon.setCouponType(type);
        coupon.setDiscountPercent(type == CouponType.PRODUCT_DISCOUNT ? discountPercent : null);
        coupon.setMaxDiscountAmount(type == CouponType.PRODUCT_DISCOUNT ? maxDiscount : null);
        coupon.setMinOrderValue(req.getMinOrderValue());
        coupon.setExpirationDate(req.getExpirationDate());

        if (req.getIsActive() != null) {
            coupon.setIsActive(req.getIsActive());
        }
    }

    private static String checkEligibility(Coupon coupon, BigDecimal subtotal) {
        if (!Boolean.TRUE.equals(coupon.getIsActive())) {
            return "Mã giảm giá đã bị khóa!";
        }
        if (coupon.getMinOrderValue() == null || coupon.getExpirationDate() == null) {
            return "Mã giảm giá chưa được cấu hình đầy đủ!";
        }
        if (coupon.getExpirationDate().isBefore(LocalDate.now(COUPON_TIME_ZONE))) {
            return "Mã giảm giá đã hết hạn!";
        }
        if (subtotal == null || subtotal.compareTo(coupon.getMinOrderValue()) < 0) {
            return "Đơn hàng chưa đạt giá trị tối thiểu " + coupon.getMinOrderValue() + "đ";
        }
        return null;
    }

    private static BigDecimal requireValid(CouponValidationResponse result) {
        if (!result.isValid()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, result.getMessage());
        }
        return result.getDiscountAmount();
    }

    private static CouponValidationResponse validCoupon(BigDecimal discount) {
        CouponValidationResponse result = new CouponValidationResponse();
        result.setValid(true);
        result.setMessage("Áp dụng mã thành công!");
        result.setDiscountAmount(discount);
        return result;
    }

    private static CouponValidationResponse invalidCoupon(String message) {
        CouponValidationResponse result = new CouponValidationResponse();
        result.setValid(false);
        result.setMessage(message);
        result.setDiscountAmount(BigDecimal.ZERO);
        return result;
    }

    private static String normalizeCode(String code) {
        return code == null || code.isBlank() ? null : code.trim().toUpperCase(Locale.ROOT);
    }
}