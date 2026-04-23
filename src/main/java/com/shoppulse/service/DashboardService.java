package com.shoppulse.service;

import com.shoppulse.dto.response.DashboardSummaryResponse;
import com.shoppulse.dto.response.RevenueTimeSeriesResponse;
import com.shoppulse.model.Order;
import com.shoppulse.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OrderRepository orderRepository;
    private final MongoTemplate mongoTemplate;

    public DashboardSummaryResponse getSummary(String userId) {
        Instant todayStart = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant todayEnd = todayStart.plus(Duration.ofDays(1));
        Instant yesterdayStart = todayStart.minus(Duration.ofDays(1));

        List<Order> todayOrders = orderRepository.findByUserIdAndOrderedAtBetween(userId, todayStart, todayEnd);
        List<Order> yesterdayOrders = orderRepository.findByUserIdAndOrderedAtBetween(userId, yesterdayStart, todayStart);

        BigDecimal todayRevenue = sumRevenue(todayOrders);
        BigDecimal yesterdayRevenue = sumRevenue(yesterdayOrders);
        long todayCount = todayOrders.size();
        long yesterdayCount = yesterdayOrders.size();
        long todayUnits = todayOrders.stream()
                .flatMap(o -> o.getItems().stream())
                .mapToLong(Order.OrderItem::getQuantity)
                .sum();

        BigDecimal todayAOV = todayCount > 0
                ? todayRevenue.divide(BigDecimal.valueOf(todayCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal yesterdayAOV = yesterdayCount > 0
                ? yesterdayRevenue.divide(BigDecimal.valueOf(yesterdayCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return DashboardSummaryResponse.builder()
                .totalRevenue(todayRevenue)
                .totalOrders(todayCount)
                .totalUnitsSold(todayUnits)
                .averageOrderValue(todayAOV)
                .comparison(DashboardSummaryResponse.ComparisonData.builder()
                        .revenueChangePercent(calcChange(yesterdayRevenue, todayRevenue))
                        .ordersChangePercent(calcChange(yesterdayCount, todayCount))
                        .aovChangePercent(calcChange(yesterdayAOV, todayAOV))
                        .build())
                .build();
    }

    public RevenueTimeSeriesResponse getRevenueTimeSeries(String userId, String period) {
        int days = switch (period) {
            case "hourly" -> 1;
            case "weekly" -> 7;
            case "monthly" -> 30;
            default -> 7; // daily default = 7 days
        };

        Instant start = Instant.now().minus(Duration.ofDays(days));
        List<Order> orders = orderRepository.findByUserIdAndOrderedAtBetween(userId, start, Instant.now());

        Map<String, List<Order>> grouped;
        if ("hourly".equals(period)) {
            grouped = orders.stream().collect(Collectors.groupingBy(
                    o -> DateTimeFormatter.ofPattern("HH:00")
                            .format(o.getOrderedAt().atZone(ZoneOffset.UTC))));
        } else {
            grouped = orders.stream().collect(Collectors.groupingBy(
                    o -> DateTimeFormatter.ofPattern("MM-dd")
                            .format(o.getOrderedAt().atZone(ZoneOffset.UTC))));
        }

        List<RevenueTimeSeriesResponse.DataPoint> dataPoints = grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> RevenueTimeSeriesResponse.DataPoint.builder()
                        .label(e.getKey())
                        .revenue(sumRevenue(e.getValue()))
                        .orders(e.getValue().size())
                        .build())
                .toList();

        return RevenueTimeSeriesResponse.builder()
                .period(period)
                .data(dataPoints)
                .build();
    }

    public Map<String, Long> getOrdersByStatus(String userId) {
        Instant start = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = start.plus(Duration.ofDays(1));
        List<Order> orders = orderRepository.findByUserIdAndOrderedAtBetween(userId, start, end);

        return orders.stream()
                .collect(Collectors.groupingBy(o -> o.getStatus().name(), Collectors.counting()));
    }

    private BigDecimal sumRevenue(List<Order> orders) {
        return orders.stream()
                .map(Order::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private double calcChange(BigDecimal previous, BigDecimal current) {
        if (previous.compareTo(BigDecimal.ZERO) == 0) return current.compareTo(BigDecimal.ZERO) > 0 ? 100.0 : 0.0;
        return current.subtract(previous)
                .divide(previous, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();
    }

    private double calcChange(long previous, long current) {
        if (previous == 0) return current > 0 ? 100.0 : 0.0;
        return ((double) (current - previous) / previous) * 100;
    }
}
