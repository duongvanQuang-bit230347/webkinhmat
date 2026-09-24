package com.eyewear.shop.repository;

import com.eyewear.shop.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Thêm hàm này cho Admin lấy toàn bộ đơn hàng
    List<Order> findAllByOrderByCreatedAtDesc();
}