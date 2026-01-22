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
public class OrderCancelledEvent implements DomainEvent {
    private UUID eventId;
    private UUID orderId;
    private LocalDateTime occurredAt;
    private int version;

    public OrderCancelledEvent(UUID orderId, LocalDateTime occurredAt) {
        this.eventId = UUID.randomUUID();
        this.orderId = orderId;
        this.occurredAt = occurredAt;
        this.version = 1;
    }
}
