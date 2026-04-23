package com.shoppulse.repository;

import com.shoppulse.model.Insight;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface InsightRepository extends MongoRepository<Insight, String> {
    List<Insight> findByUserIdOrderByCreatedAtDesc(String userId);
    List<Insight> findByUserIdAndType(String userId, Insight.InsightType type);
    List<Insight> findByUserIdAndReadFalse(String userId);
}
