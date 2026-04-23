package com.shoppulse.marketplace;

import com.shoppulse.marketplace.dto.MarketplaceOrder;
import com.shoppulse.marketplace.dto.MarketplaceProduct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Slf4j
public class AmazonConnector implements MarketplaceConnector {

    private final WebClient webClient;

    public AmazonConnector(String accessToken, String marketplaceId) {
        this.webClient = WebClient.builder()
                .baseUrl("https://sellingpartnerapi-na.amazon.com")
                .defaultHeader("x-amz-access-token", accessToken)
                .defaultHeader("x-amz-marketplace-id", marketplaceId)
                .build();
    }

    @Override
    public String getType() {
        return "AMAZON";
    }

    @Override
    public List<MarketplaceOrder> fetchOrders(String sinceDate) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/orders/v0/orders")
                            .queryParam("CreatedAfter", sinceDate)
                            .queryParam("MarketplaceIds", "ATVPDKIKX0DER")
                            .build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null) return List.of();

            @SuppressWarnings("unchecked")
            Map<String, Object> payload = (Map<String, Object>) response.get("payload");
            if (payload == null) return List.of();

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> orders = (List<Map<String, Object>>) payload.get("Orders");
            if (orders == null) return List.of();

            return orders.stream().map(this::mapOrder).toList();
        } catch (Exception e) {
            log.error("Failed to fetch Amazon orders", e);
            return List.of();
        }
    }

    @Override
    public List<MarketplaceProduct> fetchProducts() {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = webClient.get()
                    .uri("/catalog/2022-04-01/items?marketplaceIds=ATVPDKIKX0DER")
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null) return List.of();

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) response.get("items");
            if (items == null) return List.of();

            return items.stream().map(this::mapProduct).toList();
        } catch (Exception e) {
            log.error("Failed to fetch Amazon products", e);
            return List.of();
        }
    }

    @Override
    public boolean testConnection() {
        try {
            webClient.get().uri("/orders/v0/orders?CreatedAfter=2024-01-01&MarketplaceIds=ATVPDKIKX0DER")
                    .retrieve().bodyToMono(Map.class).block();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private MarketplaceOrder mapOrder(Map<String, Object> raw) {
        @SuppressWarnings("unchecked")
        Map<String, Object> amount = (Map<String, Object>) raw.getOrDefault("OrderTotal", Map.of());

        return MarketplaceOrder.builder()
                .externalId((String) raw.get("AmazonOrderId"))
                .status(mapStatus((String) raw.get("OrderStatus")))
                .totalAmount(new BigDecimal(String.valueOf(amount.getOrDefault("Amount", "0"))))
                .currency((String) amount.getOrDefault("CurrencyCode", "USD"))
                .orderedAt(Instant.parse((String) raw.get("PurchaseDate")))
                .build();
    }

    private MarketplaceProduct mapProduct(Map<String, Object> raw) {
        return MarketplaceProduct.builder()
                .externalId((String) raw.get("asin"))
                .name(String.valueOf(raw.getOrDefault("title", "Unknown")))
                .build();
    }

    private String mapStatus(String amazonStatus) {
        if (amazonStatus == null) return "PENDING";
        return switch (amazonStatus) {
            case "Shipped" -> "SHIPPED";
            case "Canceled" -> "CANCELLED";
            case "Unshipped", "PartiallyShipped" -> "PENDING";
            default -> "PENDING";
        };
    }
}
