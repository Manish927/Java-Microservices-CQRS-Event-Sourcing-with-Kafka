package com.ecommerce.orderservice.domain.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvent implements DomainEvent {
    private UUID eventId;
    private UUID orderId;
    private String customerId;
    private LocalDateTime occurredAt;
    private int version;

    public OrderCreatedEvent(UUID orderId, String customerId, LocalDateTime occurredAt) {
        this.eventId = UUID.randomUUID();
        this.orderId = orderId;
        this.customerId = customerId;
        this.occurredAt = occurredAt;
        this.version = 1;
    }
}
