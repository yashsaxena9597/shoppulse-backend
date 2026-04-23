package com.shoppulse.repository;

import com.shoppulse.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;

public interface OrderRepository extends MongoRepository<Order, String> {
    Page<Order> findByUserId(String userId, Pageable pageable);
    Page<Order> findByUserIdAndStatus(String userId, Order.OrderStatus status, Pageable pageable);
    Page<Order> findByUserIdAndMarketplace(String userId, String marketplace, Pageable pageable);

    List<Order> findByUserIdAndOrderedAtBetween(String userId, Instant start, Instant end);
    long countByUserIdAndOrderedAtBetween(String userId, Instant start, Instant end);
}
