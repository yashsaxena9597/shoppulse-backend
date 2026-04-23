package com.shoppulse.service;

import com.shoppulse.dto.response.OrderResponse;
import com.shoppulse.exception.AppException;
import com.shoppulse.model.Order;
import com.shoppulse.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    public Page<OrderResponse> getOrders(String userId, String status, String marketplace,
                                          int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "orderedAt"));

        Page<Order> orders;
        if (status != null && !status.isEmpty()) {
            orders = orderRepository.findByUserIdAndStatus(userId,
                    Order.OrderStatus.valueOf(status.toUpperCase()), pageRequest);
        } else if (marketplace != null && !marketplace.isEmpty()) {
            orders = orderRepository.findByUserIdAndMarketplace(userId, marketplace, pageRequest);
        } else {
            orders = orderRepository.findByUserId(userId, pageRequest);
        }

        return orders.map(OrderResponse::from);
    }

    public OrderResponse getOrderById(String userId, String orderId) {
        Order order = orderRepository.findById(orderId)
                .filter(o -> o.getUserId().equals(userId))
                .orElseThrow(() -> AppException.notFound("Order not found"));
        return OrderResponse.from(order);
    }

    public Map<String, Object> getRevenueBreakdown(String userId, int days) {
        Instant start = Instant.now().minusSeconds(days * 86400L);
        List<Order> orders = orderRepository.findByUserIdAndOrderedAtBetween(userId, start, Instant.now());

        Map<String, BigDecimal> byMarketplace = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getMarketplace,
                        Collectors.reducing(BigDecimal.ZERO, Order::getTotalAmount, BigDecimal::add)));

        Map<String, BigDecimal> byCategory = orders.stream()
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(
                        item -> item.getName() != null ? item.getName() : "Other",
                        Collectors.reducing(BigDecimal.ZERO, Order.OrderItem::getPrice, BigDecimal::add)));

        BigDecimal totalRevenue = orders.stream()
                .map(Order::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return Map.of(
                "totalRevenue", totalRevenue,
                "totalOrders", orders.size(),
                "byMarketplace", byMarketplace,
                "byCategory", byCategory
        );
    }
}
