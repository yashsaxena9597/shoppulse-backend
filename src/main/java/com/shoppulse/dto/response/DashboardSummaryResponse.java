package com.shoppulse.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
public class DashboardSummaryResponse {
    private BigDecimal totalRevenue;
    private long totalOrders;
    private long totalUnitsSold;
    private BigDecimal averageOrderValue;
    private ComparisonData comparison;

    @Data
    @Builder
    @AllArgsConstructor
    public static class ComparisonData {
        private double revenueChangePercent;
        private double ordersChangePercent;
        private double aovChangePercent;
    }
}
