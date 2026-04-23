package com.shoppulse.service;

import com.shoppulse.exception.AppException;
import com.shoppulse.model.Order;
import com.shoppulse.model.Product;
import com.shoppulse.repository.OrderRepository;
import com.shoppulse.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public List<Map<String, Object>> getTopSellers(String userId, int limit) {
        Instant start = Instant.now().minus(Duration.ofDays(30));
        List<Order> orders = orderRepository.findByUserIdAndOrderedAtBetween(userId, start, Instant.now());

        Map<String, BigDecimal> revenueByProduct = orders.stream()
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(
                        Order.OrderItem::getName,
                        Collectors.reducing(BigDecimal.ZERO,
                                item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())),
                                BigDecimal::add)));

        Map<String, Long> unitsByProduct = orders.stream()
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(
                        Order.OrderItem::getName,
                        Collectors.summingLong(Order.OrderItem::getQuantity)));

        return revenueByProduct.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(limit)
                .map(e -> Map.<String, Object>of(
                        "name", e.getKey(),
                        "revenue", e.getValue(),
                        "unitsSold", unitsByProduct.getOrDefault(e.getKey(), 0L)))
                .toList();
    }

    public List<Map<String, Object>> getCategoryBreakdown(String userId) {
        Instant start = Instant.now().minus(Duration.ofDays(30));
        List<Order> orders = orderRepository.findByUserIdAndOrderedAtBetween(userId, start, Instant.now());

        Map<String, BigDecimal> revenueByCategory = orders.stream()
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(
                        item -> "General",
                        Collectors.reducing(BigDecimal.ZERO, Order.OrderItem::getPrice, BigDecimal::add)));

        // Enrich with product categories if available
        List<Product> products = productRepository.findByUserId(userId);
        Map<String, String> productCategoryMap = products.stream()
                .filter(p -> p.getCategory() != null)
                .collect(Collectors.toMap(Product::getName, Product::getCategory, (a, b) -> a));

        Map<String, BigDecimal> enrichedCategories = orders.stream()
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(
                        item -> productCategoryMap.getOrDefault(item.getName(), "Other"),
                        Collectors.reducing(BigDecimal.ZERO, Order.OrderItem::getPrice, BigDecimal::add)));

        return enrichedCategories.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .map(e -> Map.<String, Object>of("category", e.getKey(), "revenue", e.getValue()))
                .toList();
    }

    public Product getProductAnalytics(String userId, String productId) {
        return productRepository.findById(productId)
                .filter(p -> p.getUserId().equals(userId))
                .orElseThrow(() -> AppException.notFound("Product not found"));
    }
}
