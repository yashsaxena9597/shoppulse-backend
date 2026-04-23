package com.shoppulse.scheduler;

import com.shoppulse.model.Product;
import com.shoppulse.model.User;
import com.shoppulse.repository.ProductRepository;
import com.shoppulse.repository.UserRepository;
import com.shoppulse.service.NotificationService;
import com.shoppulse.websocket.WebSocketEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AlertScheduler {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final NotificationService notificationService;
    private final WebSocketEventPublisher webSocketPublisher;

    @Scheduled(fixedRate = 60000) // Every 1 minute
    public void checkStockAlerts() {
        List<User> users = userRepository.findAll();

        for (User user : users) {
            List<Product> criticalProducts = productRepository.findByUserIdAndStockStatus(
                    user.getId(), Product.StockStatus.CRITICAL);

            for (Product product : criticalProducts) {
                if (user.getNotificationPreferences().isLowStock()) {
                    notificationService.sendPushNotification(
                            user.getId(),
                            "Low Stock Alert",
                            product.getName() + " is critically low (" + product.getStockLevel() + " remaining)",
                            Map.of("type", "LOW_STOCK", "productId", product.getId()));
                }

                webSocketPublisher.publishAlert("LOW_STOCK",
                        product.getName() + " stock is critical",
                        Map.of("productId", product.getId(),
                                "stockLevel", product.getStockLevel(),
                                "productName", product.getName()));
            }
        }
    }
}
