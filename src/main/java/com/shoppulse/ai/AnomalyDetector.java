package com.shoppulse.ai;

import com.shoppulse.model.Order;
import com.shoppulse.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class AnomalyDetector {

    private final OrderRepository orderRepository;
    private final AIService aiService;

    public String detectAnomalies(String userId) {
        Instant todayStart = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant todayEnd = todayStart.plus(Duration.ofDays(1));

        // Get last 7 days for baseline
        BigDecimal[] dailyRevenues = new BigDecimal[7];
        long[] dailyOrders = new long[7];
        for (int i = 1; i <= 7; i++) {
            Instant start = todayStart.minus(Duration.ofDays(i));
            Instant end = start.plus(Duration.ofDays(1));
            List<Order> orders = orderRepository.findByUserIdAndOrderedAtBetween(userId, start, end);
            dailyRevenues[i - 1] = orders.stream()
                    .map(Order::getTotalAmount).filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            dailyOrders[i - 1] = orders.size();
        }

        // Today's data
        List<Order> todayOrdersList = orderRepository.findByUserIdAndOrderedAtBetween(userId, todayStart, todayEnd);
        BigDecimal todayRevenue = todayOrdersList.stream()
                .map(Order::getTotalAmount).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avgRevenue = java.util.Arrays.stream(dailyRevenues)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(7), 2, RoundingMode.HALF_UP);

        String prompt = String.format("""
                Analyze these e-commerce metrics for anomalies:

                Today: Revenue $%s, Orders %d
                7-day avg: Revenue $%s, Orders %.0f

                Daily revenues (last 7 days): %s
                Daily orders (last 7 days): %s

                Identify any anomalies (unusual spikes or drops). If found, explain what might be happening.
                If everything looks normal, say so. Be concise (2-3 sentences max).
                """,
                todayRevenue.toPlainString(), todayOrdersList.size(),
                avgRevenue.toPlainString(),
                java.util.Arrays.stream(dailyOrders).average().orElse(0),
                java.util.Arrays.toString(dailyRevenues),
                java.util.Arrays.toString(dailyOrders)
        );

        return aiService.generateCompletion(prompt);
    }
}
