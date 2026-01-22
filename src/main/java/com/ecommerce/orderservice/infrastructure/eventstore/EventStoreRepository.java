package com.ecommerce.orderservice.infrastructure.eventstore;

import com.ecommerce.orderservice.domain.events.DomainEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class EventStoreRepository {
    private final EventStore eventStore;
    private final ObjectMapper objectMapper;

    public EventStoreRepository(EventStore eventStore, ObjectMapper objectMapper) {
        this.eventStore = eventStore;
        this.objectMapper = objectMapper;
    }

    public void saveEvents(UUID aggregateId, List<DomainEvent> events, int expectedVersion) {
        List<StoredEvent> storedEvents = eventStore.findByAggregateIdOrderByVersionAsc(aggregateId);
        
        // Optimistic concurrency control
        if (!storedEvents.isEmpty()) {
            int currentVersion = storedEvents.get(storedEvents.size() - 1).getVersion();
            if (currentVersion != expectedVersion) {
                throw new ConcurrencyException(
                    String.format("Concurrency conflict: expected version %d but found %d", 
                        expectedVersion, currentVersion));
            }
        }

        // Save new events with versioning
        int nextVersion = expectedVersion + 1;
        for (DomainEvent event : events) {
            event.setVersion(nextVersion++);
            try {
                StoredEvent storedEvent = new StoredEvent(event, aggregateId);
                storedEvent.setEventData(objectMapper.writeValueAsString(event));
                eventStore.save(storedEvent);
            } catch (JsonProcessingException e) {
                throw new RuntimeException("Failed to serialize event", e);
            }
        }
    }

    public List<DomainEvent> getEvents(UUID aggregateId) {
        List<StoredEvent> storedEvents = eventStore.findByAggregateIdOrderByVersionAsc(aggregateId);
        return storedEvents.stream()
                .map(this::deserializeEvent)
                .collect(Collectors.toList());
    }

    public List<DomainEvent> getAllEvents() {
        List<StoredEvent> storedEvents = eventStore.findAllByOrderByOccurredAtAsc();
        return storedEvents.stream()
                .map(this::deserializeEvent)
                .collect(Collectors.toList());
    }

    private DomainEvent deserializeEvent(StoredEvent storedEvent) {
        try {
            Class<?> eventClass = Class.forName(storedEvent.getEventType());
            DomainEvent event = (DomainEvent) objectMapper.readValue(storedEvent.getEventData(), eventClass);
            event.setVersion(storedEvent.getVersion());
            return event;
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize event: " + storedEvent.getEventType(), e);
        }
    }
}
