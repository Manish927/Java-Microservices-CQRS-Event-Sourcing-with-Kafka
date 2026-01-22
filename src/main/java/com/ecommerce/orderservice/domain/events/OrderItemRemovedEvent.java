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
public class OrderItemRemovedEvent implements DomainEvent {
    private UUID eventId;
    private UUID orderId;
    private String productId;
    private LocalDateTime occurredAt;
    private int version;

    public OrderItemRemovedEvent(UUID orderId, String productId, LocalDateTime occurredAt) {
        this.eventId = UUID.randomUUID();
        this.orderId = orderId;
        this.productId = productId;
        this.occurredAt = occurredAt;
        this.version = 1;
    }
}
