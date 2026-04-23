package com.shoppulse.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shoppulse.config.KafkaConfig;
import com.shoppulse.model.Order;
import com.shoppulse.websocket.WebSocketEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final WebSocketEventPublisher webSocketPublisher;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = KafkaConfig.ORDER_EVENTS_TOPIC, groupId = "shoppulse-group")
    public void handleOrderEvent(String message) {
        try {
            Order order = objectMapper.readValue(message, Order.class);
            webSocketPublisher.publishNewOrder(order);
            log.info("Consumed order event and broadcast via WebSocket: {}", order.getId());
        } catch (Exception e) {
            log.error("Failed to process order event", e);
        }
    }
}
