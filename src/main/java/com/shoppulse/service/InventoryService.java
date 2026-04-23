package com.shoppulse.service;

import com.shoppulse.model.Product;
import com.shoppulse.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ProductRepository productRepository;

    public List<Product> getInventory(String userId) {
        return productRepository.findByUserId(userId);
    }

    public List<Product> getAlerts(String userId) {
        List<Product> lowStock = productRepository.findByUserIdAndStockStatus(userId, Product.StockStatus.LOW);
        List<Product> critical = productRepository.findByUserIdAndStockStatus(userId, Product.StockStatus.CRITICAL);

        List<Product> alerts = new java.util.ArrayList<>(critical);
        alerts.addAll(lowStock);
        return alerts;
    }

    public void updateStockStatus(Product product) {
        if (product.getStockLevel() <= 0) {
            product.setStockStatus(Product.StockStatus.CRITICAL);
        } else if (product.getStockLevel() <= product.getLowStockThreshold()) {
            product.setStockStatus(Product.StockStatus.LOW);
        } else {
            product.setStockStatus(Product.StockStatus.HEALTHY);
        }
        productRepository.save(product);
    }
}
