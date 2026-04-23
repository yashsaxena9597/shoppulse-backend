package com.shoppulse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.data.mongodb.uri=mongodb://localhost:27017/shoppulse-test",
        "spring.kafka.bootstrap-servers=localhost:9092",
        "app.jwt.secret=test-secret-key-that-is-at-least-256-bits-long-for-hmac-sha",
        "app.ai.anthropic-api-key=test-key",
        "app.ai.model=claude-sonnet-4-6-20250514"
})
class ShopPulseApplicationTests {

    @Test
    void contextLoads() {
        // Verify Spring context loads
    }
}
