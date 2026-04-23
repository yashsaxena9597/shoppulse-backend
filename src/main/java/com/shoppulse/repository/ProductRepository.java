package com.shoppulse.repository;

import com.shoppulse.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ProductRepository extends MongoRepository<Product, String> {
    List<Product> findByUserId(String userId);
    List<Product> findByUserIdAndStockStatus(String userId, Product.StockStatus stockStatus);
    List<Product> findByUserIdAndStockLevelLessThanEqual(String userId, int threshold);
    List<Product> findByUserIdAndMarketplace(String userId, String marketplace);
}
