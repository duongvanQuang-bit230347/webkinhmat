package com.eyewear.shop.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardReport(
        String from,
        String to,
        Summary summary,
        List<MonthlyRevenue> monthly,
        List<TopProduct> topProducts,
        List<VipCustomer> vipCustomers) {

    public record Summary(
            BigDecimal totalRevenue,
            long completedOrders,
            BigDecimal averageOrderValue,
            long activeCustomers,
            BigDecimal previousRevenue,
            BigDecimal revenueChangePercent) {}

    public record MonthlyRevenue(
            String month,
            BigDecimal revenue,
            long completedOrders) {}

    public record TopProduct(
            Long productId,
            String productCode,
            String productName,
            long quantity,
            BigDecimal grossSales) {}

    public record VipCustomer(
            Long userId,
            String fullName,
            long completedOrders,
            BigDecimal totalSpent) {}
}