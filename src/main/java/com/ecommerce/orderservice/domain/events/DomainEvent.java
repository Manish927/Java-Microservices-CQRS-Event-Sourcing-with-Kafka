package com.ecommerce.orderservice.domain.events;

import java.time.LocalDateTime;
import java.util.UUID;

public interface DomainEvent {
    UUID getEventId();
    LocalDateTime getOccurredAt();
    int getVersion();
    void setVersion(int version);
}
