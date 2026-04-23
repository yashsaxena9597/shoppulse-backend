package com.shoppulse.websocket;

import com.shoppulse.model.Order;
import com.shoppulse.model.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public void publishNewOrder(Order order) {
        messagingTemplate.convertAndSend("/topic/orders", Map.of(
                "type", "NEW_ORDER",
                "orderId", order.getId(),
                "marketplace", order.getMarketplace(),
                "amount", order.getTotalAmount(),
                "currency", order.getCurrency(),
                "customerName", order.getCustomer() != null ? order.getCustomer().getName() : "Unknown",
                "orderedAt", order.getOrderedAt().toString()
        ));
        log.debug("Published new order event: {}", order.getId());
    }

    public void publishInventoryUpdate(Product product) {
        messagingTemplate.convertAndSend("/topic/inventory", Map.of(
                "type", "STOCK_UPDATE",
                "productId", product.getId(),
                "name", product.getName(),
                "stockLevel", product.getStockLevel(),
                "stockStatus", product.getStockStatus().name()
        ));
    }

    public void publishAlert(String alertType, String message, Map<String, Object> data) {
        messagingTemplate.convertAndSend("/topic/alerts", Map.of(
                "type", alertType,
                "message", message,
                "data", data
        ));
    }
}
