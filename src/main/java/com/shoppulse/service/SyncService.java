package com.shoppulse.service;

import com.shoppulse.marketplace.MarketplaceConnector;
import com.shoppulse.marketplace.dto.MarketplaceOrder;
import com.shoppulse.marketplace.dto.MarketplaceProduct;
import com.shoppulse.model.Marketplace;
import com.shoppulse.model.Order;
import com.shoppulse.model.Product;
import com.shoppulse.repository.MarketplaceRepository;
import com.shoppulse.repository.OrderRepository;
import com.shoppulse.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SyncService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final MarketplaceRepository marketplaceRepository;
    private final InventoryService inventoryService;

    public void syncMarketplace(Marketplace marketplace, MarketplaceConnector connector) {
        log.info("Starting sync for marketplace: {} ({})", marketplace.getName(), marketplace.getType());

        marketplace.setSyncStatus(Marketplace.SyncStatus.SYNCING);
        marketplaceRepository.save(marketplace);

        try {
            String sinceDate = marketplace.getLastSyncAt() != null
                    ? marketplace.getLastSyncAt().toString()
                    : Instant.now().minus(30, ChronoUnit.DAYS).toString();

            // Sync orders
            List<MarketplaceOrder> orders = connector.fetchOrders(sinceDate);
            for (MarketplaceOrder mOrder : orders) {
                Order order = Order.builder()
                        .userId(marketplace.getUserId())
                        .marketplaceId(marketplace.getId())
                        .marketplace(marketplace.getType().name().toLowerCase())
                        .externalOrderId(mOrder.getExternalId())
                        .status(Order.OrderStatus.valueOf(mOrder.getStatus()))
                        .totalAmount(mOrder.getTotalAmount())
                        .currency(mOrder.getCurrency())
                        .customer(Order.CustomerInfo.builder()
                                .name(mOrder.getCustomerName())
                                .email(mOrder.getCustomerEmail())
                                .country(mOrder.getCustomerCountry())
                                .state(mOrder.getCustomerState())
                                .build())
                        .orderedAt(mOrder.getOrderedAt())
                        .syncedAt(Instant.now())
                        .build();

                if (mOrder.getItems() != null) {
                    order.setItems(mOrder.getItems().stream()
                            .map(i -> Order.OrderItem.builder()
                                    .productId(i.getProductId())
                                    .name(i.getName())
                                    .quantity(i.getQuantity())
                                    .price(i.getPrice())
                                    .build())
                            .toList());
                }

                orderRepository.save(order);
            }
            log.info("Synced {} orders from {}", orders.size(), marketplace.getName());

            // Sync products
            List<MarketplaceProduct> products = connector.fetchProducts();
            for (MarketplaceProduct mProduct : products) {
                Product product = Product.builder()
                        .userId(marketplace.getUserId())
                        .marketplaceId(marketplace.getId())
                        .marketplace(marketplace.getType().name().toLowerCase())
                        .externalProductId(mProduct.getExternalId())
                        .name(mProduct.getName())
                        .category(mProduct.getCategory())
                        .price(mProduct.getPrice())
                        .stockLevel(mProduct.getStockLevel())
                        .imageUrl(mProduct.getImageUrl())
                        .syncedAt(Instant.now())
                        .build();

                inventoryService.updateStockStatus(product);
            }
            log.info("Synced {} products from {}", products.size(), marketplace.getName());

            marketplace.setSyncStatus(Marketplace.SyncStatus.ACTIVE);
            marketplace.setLastSyncAt(Instant.now());
        } catch (Exception e) {
            log.error("Sync failed for marketplace: {}", marketplace.getName(), e);
            marketplace.setSyncStatus(Marketplace.SyncStatus.ERROR);
        }

        marketplaceRepository.save(marketplace);
    }
}
