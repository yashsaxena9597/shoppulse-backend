package com.shoppulse.marketplace.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketplaceOrder {
    private String externalId;
    private String status;
    private BigDecimal totalAmount;
    private String currency;
    private String customerName;
    private String customerEmail;
    private String customerCountry;
    private String customerState;
    private List<Item> items;
    private Instant orderedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private String productId;
        private String name;
        private int quantity;
        private BigDecimal price;
    }
}
