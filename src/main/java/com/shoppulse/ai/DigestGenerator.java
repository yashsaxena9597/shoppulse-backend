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
public class DigestGenerator {

    private final AIService aiService;
    private final OrderRepository orderRepository;

    public String generateDailyDigest(String userId) {
        Instant yesterdayStart = LocalDate.now().minusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant yesterdayEnd = yesterdayStart.plus(Duration.ofDays(1));

        List<Order> orders = orderRepository.findByUserIdAndOrderedAtBetween(userId, yesterdayStart, yesterdayEnd);

        BigDecimal revenue = orders.stream()
                .map(Order::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalUnits = orders.stream()
                .flatMap(o -> o.getItems() != null ? o.getItems().stream() : java.util.stream.Stream.empty())
                .mapToLong(Order.OrderItem::getQuantity)
                .sum();

        String prompt = String.format("""
                You are an e-commerce analytics assistant. Generate a brief daily performance summary for a seller.

                Yesterday's metrics:
                - Total Orders: %d
                - Total Revenue: $%s
                - Total Units Sold: %d
                - Average Order Value: $%s

                Write a 3-4 sentence summary highlighting key takeaways, trends, and any actionable recommendations.
                Be concise and data-driven. Use a professional tone.
                """,
                orders.size(),
                revenue.toPlainString(),
                totalUnits,
                orders.isEmpty() ? "0" : revenue.divide(BigDecimal.valueOf(orders.size()), 2, java.math.RoundingMode.HALF_UP).toPlainString()
        );

        return aiService.generateCompletion(prompt);
    }
}
