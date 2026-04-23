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
public class ShopifyConnector implements MarketplaceConnector {

    private final WebClient webClient;
    private final String shopDomain;

    public ShopifyConnector(String shopDomain, String accessToken) {
        this.shopDomain = shopDomain;
        this.webClient = WebClient.builder()
                .baseUrl("https://" + shopDomain + "/admin/api/2024-01")
                .defaultHeader("X-Shopify-Access-Token", accessToken)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Override
    public String getType() {
        return "SHOPIFY";
    }

    @Override
    public List<MarketplaceOrder> fetchOrders(String sinceDate) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/orders.json")
                            .queryParam("status", "any")
                            .queryParam("created_at_min", sinceDate)
                            .queryParam("limit", 250)
                            .build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null || !response.containsKey("orders")) {
                return List.of();
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> orders = (List<Map<String, Object>>) response.get("orders");

            return orders.stream().map(this::mapOrder).toList();
        } catch (Exception e) {
            log.error("Failed to fetch Shopify orders", e);
            return List.of();
        }
    }

    @Override
    public List<MarketplaceProduct> fetchProducts() {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = webClient.get()
                    .uri("/products.json?limit=250")
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null || !response.containsKey("products")) {
                return List.of();
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> products = (List<Map<String, Object>>) response.get("products");

            return products.stream().map(this::mapProduct).toList();
        } catch (Exception e) {
            log.error("Failed to fetch Shopify products", e);
            return List.of();
        }
    }

    @Override
    public boolean testConnection() {
        try {
            webClient.get().uri("/shop.json").retrieve().bodyToMono(Map.class).block();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private MarketplaceOrder mapOrder(Map<String, Object> raw) {
        @SuppressWarnings("unchecked")
        Map<String, Object> customer = (Map<String, Object>) raw.getOrDefault("customer", Map.of());

        return MarketplaceOrder.builder()
                .externalId(String.valueOf(raw.get("id")))
                .status(mapOrderStatus((String) raw.get("financial_status")))
                .totalAmount(new BigDecimal(String.valueOf(raw.get("total_price"))))
                .currency((String) raw.get("currency"))
                .customerName(customer.get("first_name") + " " + customer.get("last_name"))
                .customerEmail((String) customer.get("email"))
                .orderedAt(Instant.parse((String) raw.get("created_at")))
                .build();
    }

    private MarketplaceProduct mapProduct(Map<String, Object> raw) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> variants = (List<Map<String, Object>>) raw.getOrDefault("variants", List.of());
        Map<String, Object> firstVariant = variants.isEmpty() ? Map.of() : variants.get(0);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> images = (List<Map<String, Object>>) raw.getOrDefault("images", List.of());

        return MarketplaceProduct.builder()
                .externalId(String.valueOf(raw.get("id")))
                .name((String) raw.get("title"))
                .category((String) raw.get("product_type"))
                .price(new BigDecimal(String.valueOf(firstVariant.getOrDefault("price", "0"))))
                .stockLevel(((Number) firstVariant.getOrDefault("inventory_quantity", 0)).intValue())
                .imageUrl(images.isEmpty() ? null : (String) images.get(0).get("src"))
                .build();
    }

    private String mapOrderStatus(String shopifyStatus) {
        if (shopifyStatus == null) return "PENDING";
        return switch (shopifyStatus) {
            case "paid" -> "SHIPPED";
            case "refunded", "partially_refunded" -> "RETURNED";
            case "voided" -> "CANCELLED";
            default -> "PENDING";
        };
    }
}
