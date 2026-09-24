package com.eyewear.shop.service;

import com.eyewear.shop.entity.Order;
import com.eyewear.shop.repository.OrderRepository;
import com.eyewear.shop.repository.ProductRepository;
import com.eyewear.shop.repository.UserRepository;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;

    // DTO nội bộ dùng để trả dữ liệu ra dạng JSON
    @Data
    @Builder
    public static class DashboardStats {
        private BigDecimal totalRevenue; // Tổng doanh thu (chỉ tính đơn đã hoàn thành)
        private long totalOrders;        // Tổng số đơn hàng
        private long pendingOrders;      // Số đơn đang chờ xác nhận
        private long totalProducts;      // Tổng số sản phẩm đang bán
        private long totalCustomers;     // Tổng số tài khoản khách hàng
    }

    public DashboardStats getStats() {
        // Tính tổng doanh thu COD từ các đơn có trạng thái COMPLETED
        BigDecimal totalRevenue = orderRepo.findAll().stream()
                .filter(o -> o.getStatus() == Order.OrderStatus.COMPLETED)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Đếm số đơn hàng đang chờ xác nhận (PENDING)
        long pending = orderRepo.findAll().stream()
                .filter(o -> o.getStatus() == Order.OrderStatus.PENDING)
                .count();

        return DashboardStats.builder()
                .totalRevenue(totalRevenue)
                .totalOrders(orderRepo.count())
                .pendingOrders(pending)
                .totalProducts(productRepo.count())
                .totalCustomers(userRepo.count())
                .build();
    }
}