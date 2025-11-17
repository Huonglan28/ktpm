package com.paymentservice.infrastructure.kafka;

import com.paymentservice.domain.Payment;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventConsumer {

    private final PaymentEventProducer producer;

    public PaymentEventConsumer(PaymentEventProducer producer) {
        this.producer = producer;
    }

    @KafkaListener(topics = "order.created", groupId = "payment-service")
    public void listen(@Payload String message) {
        System.out.println("[Payment Service] Nhận sự kiện ORDER CREATED: " + message);

        // Giả lập parse JSON
        String orderId = message.replace("orderId=", "").trim();

        Payment payment = new Payment(orderId, 100.0);
        boolean ok = payment.process();

        if (ok) {
            producer.sendPaymentDoneEvent(orderId);
        } else {
            producer.sendPaymentFailedEvent(orderId);
        }
    }
}
