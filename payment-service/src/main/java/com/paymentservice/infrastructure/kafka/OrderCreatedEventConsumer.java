package com.paymentservice.infrastructure.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderCreatedEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(OrderCreatedEventConsumer.class);

    @KafkaListener(topics = "order.created", groupId = "payment-service")
    public void listen(String message) {
        log.info("[Payment] Received order.created message: {}", message);
        // parse message if JSON (simple parse)
        // do payment logic (mock success) then optionally publish payment.done to kafka
        // For demo, just log success:
        log.info("[Payment] Processed payment for message: {}", message);
    }
}
