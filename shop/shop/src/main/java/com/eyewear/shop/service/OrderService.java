package com.eyewear.shop.service;

import com.eyewear.shop.dto.OrderDTO.*;
import com.eyewear.shop.entity.*;
import com.eyewear.shop.repository.CartItemRepository;
import com.eyewear.shop.repository.OrderRepository;
import com.eyewear.shop.repository.PrescriptionRepository;
import com.eyewear.shop.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;
    private final CartItemRepository cartRepo;
    private final PrescriptionRepository prescriptionRepo;
    private final CouponService couponService;

    @Transactional
    public Order createOrder(CheckoutRequest req) {
        Order order = Order.builder()
                .userId(req.getUserId())
                .customerName(req.getCustomerName())
                .phone(req.getPhone())
                .shippingAddress(req.getShippingAddress())
                .note(req.getNote())
                .build();

        BigDecimal total = BigDecimal.ZERO;
        List<OrderDetail> details = new ArrayList<>();

        for (OrderItem item : req.getItems()) {
            Product p = productRepo.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException(
                            "Không tìm thấy sản phẩm ID: " + item.getProductId()));

            if (p.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException("Sản phẩm [" + p.getName() + "] không đủ số lượng!");
            }

            p.setStockQuantity(p.getStockQuantity() - item.getQuantity());
            productRepo.save(p);

            BigDecimal price = p.getPrice();
            total = total.add(price.multiply(BigDecimal.valueOf(item.getQuantity())));

            OrderDetail detail = OrderDetail.builder()
                    .order(order)
                    .product(p)
                    .quantity(item.getQuantity())
                    .unitPrice(price)
                    .hasPrescription(item.getHasPrescription() != null && item.getHasPrescription())
                    .leftEyeSph(item.getLeftEyeSph())
                    .leftEyeCyl(item.getLeftEyeCyl())
                    .leftEyeAxis(item.getLeftEyeAxis())
                    .rightEyeSph(item.getRightEyeSph())
                    .rightEyeCyl(item.getRightEyeCyl())
                    .rightEyeAxis(item.getRightEyeAxis())
                    .pd(item.getPd())
                    .build();

            details.add(detail);
        }

        applyVouchers(order, req.getCouponCode(), req.getShippingCouponCode(), total);
        order.setOrderDetails(details);
        return orderRepo.save(order);
    }

    @Transactional
    public Order checkoutFromCart(Long userId, CartCheckoutRequest req) {
        List<CartItem> cartItems = cartRepo.findByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Giỏ hàng đang trống!");
        }

        Order order = Order.builder()
                .userId(userId)
                .customerName(req.getCustomerName())
                .phone(req.getPhone())
                .shippingAddress(req.getShippingAddress())
                .note(req.getNote())
                .build();

        Prescription p = null;
        if (req.getPrescriptionId() != null) {
            p = prescriptionRepo.findById(req.getPrescriptionId()).orElse(null);
        }

        BigDecimal total = BigDecimal.ZERO;
        List<OrderDetail> details = new ArrayList<>();

        for (CartItem item : cartItems) {
            Product prod = item.getProduct();

            if (prod.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException("Sản phẩm [" + prod.getName() + "] không đủ số lượng!");
            }

            prod.setStockQuantity(prod.getStockQuantity() - item.getQuantity());
            productRepo.save(prod);

            BigDecimal price = prod.getPrice();
            total = total.add(price.multiply(BigDecimal.valueOf(item.getQuantity())));

            OrderDetail detail = OrderDetail.builder()
                    .order(order)
                    .product(prod)
                    .quantity(item.getQuantity())
                    .unitPrice(price)
                    .hasPrescription(p != null)
                    .build();

            if (p != null) {
                detail.setLeftEyeSph(p.getLeftEyeSph());
                detail.setLeftEyeCyl(p.getLeftEyeCyl());
                detail.setLeftEyeAxis(p.getLeftEyeAxis());
                detail.setRightEyeSph(p.getRightEyeSph());
                detail.setRightEyeCyl(p.getRightEyeCyl());
                detail.setRightEyeAxis(p.getRightEyeAxis());
                detail.setPd(p.getPd());
            }

            details.add(detail);
        }

        applyVouchers(order, req.getCouponCode(), req.getShippingCouponCode(), total);
        order.setOrderDetails(details);
        orderRepo.save(order);
        cartRepo.deleteAllByUserId(userId);
        return order;
    }

    private void applyVouchers(Order order, String couponCode,
                               String shippingCouponCode, BigDecimal subtotal) {
        CouponService.Pricing pricing = couponService.price(
                couponCode, shippingCouponCode, subtotal);

        order.setOriginalAmount(subtotal);
        order.setCouponCode(pricing.couponCode());
        order.setDiscountAmount(pricing.productDiscount());
        order.setShippingFee(pricing.shippingFee());
        order.setShippingCouponCode(pricing.shippingCouponCode());
        order.setShippingDiscountAmount(pricing.shippingDiscount());
        order.setTotalAmount(subtotal.add(pricing.shippingFee())
                .subtract(pricing.productDiscount())
                .subtract(pricing.shippingDiscount()));
    }

    public List<Order> getOrdersByUser(Long userId) {
        return orderRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Order> getAllOrders() {
        return orderRepo.findAllByOrderByCreatedAtDesc();
    }

    public Order getOrderDetails(Long orderId) {
        return orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));
    }

    @Transactional
    public Order cancelOrder(Long orderId) {
        Order order = getOrderDetails(orderId);
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw new RuntimeException("Chỉ được hủy đơn khi đang chờ xác nhận!");
        }

        for (OrderDetail detail : order.getOrderDetails()) {
            Product prod = detail.getProduct();
            prod.setStockQuantity(prod.getStockQuantity() + detail.getQuantity());
            productRepo.save(prod);
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        return orderRepo.save(order);
    }

    public Order updateStatus(Long orderId, Order.OrderStatus status) {
        Order order = getOrderDetails(orderId);
        order.setStatus(status);
        return orderRepo.save(order);
    }
}