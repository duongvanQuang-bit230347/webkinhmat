package com.eyewear.shop.service;

import com.eyewear.shop.dto.DashboardReport;
import com.eyewear.shop.dto.DashboardReport.MonthlyRevenue;
import com.eyewear.shop.dto.DashboardReport.Summary;
import com.eyewear.shop.dto.DashboardReport.TopProduct;
import com.eyewear.shop.dto.DashboardReport.VipCustomer;
import com.eyewear.shop.entity.Order;
import com.eyewear.shop.entity.User;
import com.eyewear.shop.repository.DashboardReportRepository;
import com.eyewear.shop.repository.DashboardReportRepository.MonthlyTotals;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardReportService {
    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final Order.OrderStatus COMPLETED = Order.OrderStatus.COMPLETED;
    private static final User.Role CUSTOMER = User.Role.CUSTOMER;
    private static final PageRequest TOP_TEN = PageRequest.of(0, 10);

    private final DashboardReportRepository reportRepo;

    @Transactional(readOnly = true)
    public DashboardReport report(String fromParam, String toParam) {
        LocalDateTime now = LocalDateTime.now(VIETNAM);
        YearMonth currentMonth = YearMonth.from(now);
        YearMonth to = parseMonth(toParam, currentMonth);
        YearMonth from = parseMonth(fromParam, to.minusMonths(5));
        long monthCount = ChronoUnit.MONTHS.between(from, to) + 1;

        if (monthCount < 1 || monthCount > 12 || to.isAfter(currentMonth)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Chọn khoảng từ 1 đến 12 tháng, kết thúc chậm nhất ở tháng hiện tại.");
        }

        LocalDateTime start = from.atDay(1).atStartOfDay();
        LocalDateTime end = to.equals(currentMonth)
                ? now
                : to.plusMonths(1).atDay(1).atStartOfDay();

        LocalDateTime previousStart = from.minusMonths(monthCount).atDay(1).atStartOfDay();
        LocalDateTime previousEnd = end.minusMonths(monthCount);

        var totals = reportRepo.totals(COMPLETED, CUSTOMER, start, end);
        var previous = reportRepo.totals(COMPLETED, CUSTOMER, previousStart, previousEnd);

        BigDecimal revenue = zeroIfNull(totals.getRevenue());
        BigDecimal previousRevenue = zeroIfNull(previous.getRevenue());
        long completedOrders = totals.getCompletedOrders();

        BigDecimal average = completedOrders == 0 ? BigDecimal.ZERO
                : revenue.divide(BigDecimal.valueOf(completedOrders), 0, RoundingMode.HALF_UP);

        BigDecimal change = previousRevenue.signum() <= 0 ? null
                : revenue.subtract(previousRevenue)
                .movePointRight(2)
                .divide(previousRevenue, 1, RoundingMode.HALF_UP);

        Map<YearMonth, MonthlyTotals> totalsByMonth = new HashMap<>();
        for (MonthlyTotals row : reportRepo.monthly(COMPLETED, start, end)) {
            totalsByMonth.put(YearMonth.of(row.getReportYear(), row.getReportMonth()), row);
        }

        List<MonthlyRevenue> monthly = new ArrayList<>();
        for (YearMonth month = from; !month.isAfter(to); month = month.plusMonths(1)) {
            MonthlyTotals row = totalsByMonth.get(month);
            monthly.add(new MonthlyRevenue(
                    month.toString(),
                    row == null ? BigDecimal.ZERO : zeroIfNull(row.getRevenue()),
                    row == null ? 0 : row.getCompletedOrders()));
        }

        List<TopProduct> products = reportRepo.topProducts(COMPLETED, start, end, TOP_TEN)
                .stream()
                .map(row -> new TopProduct(
                        row.getProductId(), row.getProductCode(), row.getProductName(),
                        row.getQuantity(), zeroIfNull(row.getGrossSales())))
                .toList();

        List<VipCustomer> customers = reportRepo
                .vipCustomers(COMPLETED, CUSTOMER, start, end, TOP_TEN)
                .stream()
                .map(row -> new VipCustomer(
                        row.getUserId(), row.getFullName(),
                        row.getCompletedOrders(), zeroIfNull(row.getTotalSpent())))
                .toList();

        Summary summary = new Summary(
                revenue, completedOrders, average, totals.getActiveCustomers(),
                previousRevenue, change);

        return new DashboardReport(from.toString(), to.toString(), summary, monthly, products, customers);
    }

    private static YearMonth parseMonth(String value, YearMonth defaultMonth) {
        if (value == null || value.isBlank()) {
            return defaultMonth;
        }

        try {
            YearMonth month = YearMonth.parse(value.trim());
            if (month.getYear() < 1900 || month.getYear() > 9999) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Năm phải nằm trong khoảng 1900–9999.");
            }
            return month;
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Tháng phải có định dạng YYYY-MM.");
        }
    }

    private static BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}