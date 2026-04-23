package com.shoppulse.repository;

import com.shoppulse.model.Marketplace;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MarketplaceRepository extends MongoRepository<Marketplace, String> {
    List<Marketplace> findByUserId(String userId);
    List<Marketplace> findBySyncStatus(Marketplace.SyncStatus status);
}
