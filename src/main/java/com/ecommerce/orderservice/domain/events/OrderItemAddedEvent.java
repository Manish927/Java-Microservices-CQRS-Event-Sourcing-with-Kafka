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
public class OrderItemAddedEvent implements DomainEvent {
    private UUID eventId;
    private UUID orderId;
    private String productId;
    private String productName;
    private int quantity;
    private BigDecimal price;
    private LocalDateTime occurredAt;
    private int version;

    public OrderItemAddedEvent(UUID orderId, String productId, String productName, 
                              int quantity, BigDecimal price, LocalDateTime occurredAt) {
        this.eventId = UUID.randomUUID();
        this.orderId = orderId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.occurredAt = occurredAt;
        this.version = 1;
    }
}
