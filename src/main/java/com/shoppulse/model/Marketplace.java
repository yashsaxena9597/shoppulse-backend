package com.shoppulse.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "marketplaces")
public class Marketplace {
    @Id
    private String id;

    @Indexed
    private String userId;

    private MarketplaceType type;
    private String name;
    private Map<String, String> credentials;
    private Instant lastSyncAt;

    @Builder.Default
    private SyncStatus syncStatus = SyncStatus.ACTIVE;

    @CreatedDate
    private Instant createdAt;

    public enum MarketplaceType {
        SHOPIFY, AMAZON
    }

    public enum SyncStatus {
        ACTIVE, ERROR, SYNCING
    }
}
