package com.shoppulse.dto.response;

import com.shoppulse.model.Order;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class OrderResponse {
    private String id;
    private String marketplace;
    private String externalOrderId;
    private String status;
    private BigDecimal totalAmount;
    private String currency;
    private List<Order.OrderItem> items;
    private Order.CustomerInfo customer;
    private Instant orderedAt;

    public static OrderResponse from(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .marketplace(order.getMarketplace())
                .externalOrderId(order.getExternalOrderId())
                .status(order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .items(order.getItems())
                .customer(order.getCustomer())
                .orderedAt(order.getOrderedAt())
                .build();
    }
}
