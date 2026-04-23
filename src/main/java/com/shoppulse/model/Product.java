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

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "products")
@CompoundIndex(def = "{'userId': 1, 'marketplace': 1}")
public class Product {
    @Id
    private String id;

    @Indexed
    private String userId;

    private String marketplaceId;
    private String marketplace;
    private String externalProductId;
    private String name;
    private String category;
    private BigDecimal price;
    private int stockLevel;
    private StockStatus stockStatus;

    @Builder.Default
    private int lowStockThreshold = 20;

    private double salesVelocity;
    private String imageUrl;
    private Instant syncedAt;

    public enum StockStatus {
        HEALTHY, LOW, CRITICAL
    }
}
