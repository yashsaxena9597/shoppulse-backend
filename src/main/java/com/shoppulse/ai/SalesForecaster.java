package com.shoppulse.ai;

import com.shoppulse.model.Order;
import com.shoppulse.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class SalesForecaster {

    private final OrderRepository orderRepository;
    private final AIService aiService;

    public String forecast(String userId, int daysAhead) {
        Instant start = Instant.now().minus(Duration.ofDays(30));
        List<Order> orders = orderRepository.findByUserIdAndOrderedAtBetween(userId, start, Instant.now());

        BigDecimal totalRevenue = orders.stream()
                .map(Order::getTotalAmount).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String prompt = String.format("""
                Based on this e-commerce data, provide a %d-day revenue forecast:

                Last 30 days:
                - Total Revenue: $%s
                - Total Orders: %d
                - Daily avg revenue: $%s
                - Daily avg orders: %.1f

                Provide a brief forecast with estimated revenue range (low/high) for the next %d days.
                Include confidence level and key assumptions. Be concise.
                """,
                daysAhead,
                totalRevenue.toPlainString(),
                orders.size(),
                orders.isEmpty() ? "0" : totalRevenue.divide(BigDecimal.valueOf(30), 2, java.math.RoundingMode.HALF_UP).toPlainString(),
                orders.size() / 30.0,
                daysAhead
        );

        return aiService.generateCompletion(prompt);
    }
}
