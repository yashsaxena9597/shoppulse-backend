package com.shoppulse.service;

import com.shoppulse.model.Order;
import com.shoppulse.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final OrderRepository orderRepository;

    public Map<String, Object> getOverview(String userId) {
        Instant start = Instant.now().minus(Duration.ofDays(30));
        List<Order> orders = orderRepository.findByUserIdAndOrderedAtBetween(userId, start, Instant.now());

        Set<String> allEmails = orders.stream()
                .filter(o -> o.getCustomer() != null && o.getCustomer().getEmail() != null)
                .map(o -> o.getCustomer().getEmail())
                .collect(Collectors.toSet());

        // Simple heuristic: customers with >1 order are "returning"
        Map<String, Long> orderCountByCustomer = orders.stream()
                .filter(o -> o.getCustomer() != null && o.getCustomer().getEmail() != null)
                .collect(Collectors.groupingBy(o -> o.getCustomer().getEmail(), Collectors.counting()));

        long returning = orderCountByCustomer.values().stream().filter(c -> c > 1).count();
        long newCustomers = allEmails.size() - returning;

        return Map.of(
                "totalCustomers", allEmails.size(),
                "newCustomers", newCustomers,
                "returningCustomers", returning
        );
    }

    public List<Map<String, Object>> getTopCustomers(String userId, int limit) {
        Instant start = Instant.now().minus(Duration.ofDays(90));
        List<Order> orders = orderRepository.findByUserIdAndOrderedAtBetween(userId, start, Instant.now());

        Map<String, BigDecimal> spendByCustomer = orders.stream()
                .filter(o -> o.getCustomer() != null && o.getCustomer().getEmail() != null)
                .collect(Collectors.groupingBy(
                        o -> o.getCustomer().getEmail(),
                        Collectors.reducing(BigDecimal.ZERO, Order::getTotalAmount, BigDecimal::add)));

        Map<String, String> nameMap = orders.stream()
                .filter(o -> o.getCustomer() != null && o.getCustomer().getEmail() != null)
                .collect(Collectors.toMap(
                        o -> o.getCustomer().getEmail(),
                        o -> o.getCustomer().getName() != null ? o.getCustomer().getName() : "Unknown",
                        (a, b) -> a));

        return spendByCustomer.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(limit)
                .map(e -> Map.<String, Object>of(
                        "email", e.getKey(),
                        "name", nameMap.getOrDefault(e.getKey(), "Unknown"),
                        "totalSpend", e.getValue()))
                .toList();
    }

    public List<Map<String, Object>> getGeoDistribution(String userId) {
        Instant start = Instant.now().minus(Duration.ofDays(30));
        List<Order> orders = orderRepository.findByUserIdAndOrderedAtBetween(userId, start, Instant.now());

        Map<String, Long> byCountry = orders.stream()
                .filter(o -> o.getCustomer() != null && o.getCustomer().getCountry() != null)
                .collect(Collectors.groupingBy(o -> o.getCustomer().getCountry(), Collectors.counting()));

        return byCountry.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> Map.<String, Object>of("country", e.getKey(), "orders", e.getValue()))
                .toList();
    }
}
