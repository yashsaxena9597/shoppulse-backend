package com.shoppulse.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "orders")
@CompoundIndex(def = "{'userId': 1, 'orderedAt': -1}")
@CompoundIndex(def = "{'userId': 1, 'marketplace': 1}")
public class Order {
    @Id
    private String id;

    @Indexed
    private String userId;

    private String marketplaceId;
    private String marketplace;
    private String externalOrderId;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private String currency;
    private List<OrderItem> items;
    private CustomerInfo customer;

    @Indexed
    private Instant orderedAt;
    private Instant syncedAt;

    public enum OrderStatus {
        PENDING, SHIPPED, DELIVERED, RETURNED, CANCELLED
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderItem {
        private String productId;
        private String name;
        private int quantity;
        private BigDecimal price;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CustomerInfo {
        private String name;
        private String email;
        private String country;
        private String state;
    }
}
