package com.ecommerce.orderservice.domain.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderConfirmedEvent implements DomainEvent {
    private UUID eventId;
    private UUID orderId;
    private String customerId;
    private BigDecimal totalAmount;
    private LocalDateTime occurredAt;
    private int version;

    public OrderConfirmedEvent(UUID orderId, String customerId, BigDecimal totalAmount, LocalDateTime occurredAt) {
        this.eventId = UUID.randomUUID();
        this.orderId = orderId;
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.occurredAt = occurredAt;
        this.version = 1;
    }
}
