package com.shoppulse.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shoppulse.config.KafkaConfig;
import com.shoppulse.model.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishOrderCreated(Order order) {
        try {
            String payload = objectMapper.writeValueAsString(order);
            kafkaTemplate.send(KafkaConfig.ORDER_EVENTS_TOPIC, order.getId(), payload);
            log.info("Published order event to Kafka: {}", order.getId());
        } catch (Exception e) {
            log.error("Failed to publish order event", e);
        }
    }
}
