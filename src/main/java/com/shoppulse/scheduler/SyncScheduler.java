package com.shoppulse.scheduler;

import com.shoppulse.marketplace.AmazonConnector;
import com.shoppulse.marketplace.MarketplaceConnector;
import com.shoppulse.marketplace.ShopifyConnector;
import com.shoppulse.model.Marketplace;
import com.shoppulse.repository.MarketplaceRepository;
import com.shoppulse.service.SyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SyncScheduler {

    private final MarketplaceRepository marketplaceRepository;
    private final SyncService syncService;

    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void syncAllMarketplaces() {
        List<Marketplace> marketplaces = marketplaceRepository.findBySyncStatus(Marketplace.SyncStatus.ACTIVE);
        log.info("Scheduled sync: {} active marketplaces", marketplaces.size());

        for (Marketplace marketplace : marketplaces) {
            try {
                MarketplaceConnector connector = createConnector(marketplace);
                if (connector != null) {
                    syncService.syncMarketplace(marketplace, connector);
                }
            } catch (Exception e) {
                log.error("Scheduled sync failed for: {}", marketplace.getName(), e);
            }
        }
    }

    private MarketplaceConnector createConnector(Marketplace marketplace) {
        return switch (marketplace.getType()) {
            case SHOPIFY -> new ShopifyConnector(
                    marketplace.getCredentials().get("shopDomain"),
                    marketplace.getCredentials().get("accessToken"));
            case AMAZON -> new AmazonConnector(
                    marketplace.getCredentials().get("refreshToken"),
                    marketplace.getCredentials().get("marketplaceId"));
        };
    }
}
