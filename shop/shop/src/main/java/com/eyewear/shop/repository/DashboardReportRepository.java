package com.eyewear.shop.repository;

import com.eyewear.shop.entity.Order;
import com.eyewear.shop.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface DashboardReportRepository extends Repository<Order, Long> {

    @Query("""
            select sum(o.totalAmount) as revenue,
                   count(o.id) as completedOrders,
                   count(distinct u.id) as activeCustomers
            from Order o
            left join User u on u.id = o.userId and u.role = :customer
            where o.status = :status
                  and o.createdAt >= :start and o.createdAt < :end
            """)
    Totals totals(
            @Param("status") Order.OrderStatus status,
            @Param("customer") User.Role customer,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("""
            select year(o.createdAt) as reportYear,
                   month(o.createdAt) as reportMonth,
                   sum(o.totalAmount) as revenue,
                   count(o.id) as completedOrders
            from Order o
            where o.status = :status
                  and o.createdAt >= :start and o.createdAt < :end
            group by year(o.createdAt), month(o.createdAt)
            """)
    List<MonthlyTotals> monthly(
            @Param("status") Order.OrderStatus status,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("""
            select p.id as productId,
                   p.productCode as productCode,
                   p.name as productName,
                   sum(d.quantity) as quantity,
                   sum(d.unitPrice * d.quantity) as grossSales
            from OrderDetail d
            join d.order o
            join d.product p
            where o.status = :status
                  and o.createdAt >= :start and o.createdAt < :end
                  and d.quantity > 0
            group by p.id, p.productCode, p.name
            order by sum(d.quantity) desc, p.id asc
            """)
    List<ProductTotals> topProducts(
            @Param("status") Order.OrderStatus status,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            Pageable limit);

    @Query("""
            select u.id as userId,
                   u.fullName as fullName,
                   count(o.id) as completedOrders,
                   sum(o.totalAmount) as totalSpent
            from Order o, User u
            where u.id = o.userId and u.role = :customer
                  and o.status = :status
                  and o.createdAt >= :start and o.createdAt < :end
            group by u.id, u.fullName
            order by coalesce(sum(o.totalAmount), 0) desc,
                     count(o.id) desc, u.id asc
            """)
    List<CustomerTotals> vipCustomers(
            @Param("status") Order.OrderStatus status,
            @Param("customer") User.Role customer,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            Pageable limit);

    interface Totals {
        BigDecimal getRevenue();
        long getCompletedOrders();
        long getActiveCustomers();
    }

    interface MonthlyTotals {
        int getReportYear();
        int getReportMonth();
        BigDecimal getRevenue();
        long getCompletedOrders();
    }

    interface ProductTotals {
        Long getProductId();
        String getProductCode();
        String getProductName();
        long getQuantity();
        BigDecimal getGrossSales();
    }

    interface CustomerTotals {
        Long getUserId();
        String getFullName();
        long getCompletedOrders();
        BigDecimal getTotalSpent();
    }
}