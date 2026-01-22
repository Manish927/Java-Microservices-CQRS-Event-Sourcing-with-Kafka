package com.ecommerce.orderservice.infrastructure.eventstore;

import com.ecommerce.orderservice.domain.events.DomainEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.UUID;

@Document(collection = "events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StoredEvent {
    @Id
    private String id;
    private UUID eventId;
    private UUID aggregateId;
    private String eventType;
    private String eventData; // JSON serialized event
    private int version;
    private LocalDateTime occurredAt;
    private LocalDateTime storedAt;

    public StoredEvent(DomainEvent event, UUID aggregateId) {
        this.eventId = event.getEventId();
        this.aggregateId = aggregateId;
        this.eventType = event.getClass().getName();
        this.version = event.getVersion();
        this.occurredAt = event.getOccurredAt();
        this.storedAt = LocalDateTime.now();
    }
}
