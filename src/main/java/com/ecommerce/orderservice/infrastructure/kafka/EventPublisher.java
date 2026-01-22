package com.ecommerce.orderservice.infrastructure.kafka;

import com.ecommerce.orderservice.domain.events.DomainEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class EventPublisher {
    private static final Logger logger = LoggerFactory.getLogger(EventPublisher.class);
    private static final String TOPIC = "order-events";
    
    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;

    public EventPublisher(KafkaTemplate<String, DomainEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(DomainEvent event) {
        try {
            String key = event.getClass().getSimpleName();
            // Execute in transaction for exactly-once delivery
            kafkaTemplate.executeInTransaction(operations -> {
                operations.send(TOPIC, key, event);
                logger.info("Published event {} to topic {} (transactional)", event.getClass().getSimpleName(), TOPIC);
                return true;
            });
        } catch (Exception e) {
            logger.error("Failed to publish event to Kafka", e);
            throw new RuntimeException("Failed to publish event", e);
        }
    }
}
