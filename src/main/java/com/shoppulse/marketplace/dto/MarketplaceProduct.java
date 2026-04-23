package com.shoppulse.marketplace.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketplaceProduct {
    private String externalId;
    private String name;
    private String category;
    private BigDecimal price;
    private int stockLevel;
    private String imageUrl;
}
